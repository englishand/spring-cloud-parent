默认端口号：15672
RabbitMQ安装的时候会占用几个端口，防火墙和其他安全工具可能会阻止RabbitMQ绑定到端口。当这种情况发生时，RabbitMQ将无法启动。确保可以打开以下端口,当然也可以安装好后自己通过修改配置文件来修改占用的端口，然后开启服务。
如开启了windows版的防火墙，把以下的端口开放（关闭了windows防火墙的可以略过）

4369：epmd，RabbitMQ节点和CLI工具使用的对等发现服务
5672,5671：由AMQP 0-9-1和1.0客户端使用，不带TLS和TLS
25672：Erlang分发用于节点间和CLI工具通信，并从动态范围分配（默认情况下限制为单个端口，计算为AMQP端口+ 20000）。有关详细信息，请参阅网络指南。
15672：HTTP API客户端和rabbitmqadmin（仅当启用管理插件时）
61613,61414：没有和使用TLS的STOMP客户端（只有启用了STOMP插件）
1883,8883 :MQTT客户端没有和带有TLS，如果启用了MQTT插件
15674：STOMP-over-WebSockets客户端（只有启用了Web STOMP插件）
15675：MQTT-over-WebSockets客户端（仅当启用了Web MQTT插件时）
————————————————
7种消息收发方式
1.hello word 
2.work
这两种都是消息提供者直连消息队列，消费者去消费队列中的消息，第二种是多线程模式即多个监听
3.publish/subscribe:一个生产者，一个交换机，两个队列，两个消费者
3.1直连交换机
DirectExchange 的路由策略是将消息队列绑定到一个DirectExchange 上，当一条消息到达DirectExchange 时会被转发到与该条消息routing key相同的Queue上。
例如消息队列名为“hello-queue”，则routingkey为“hello-queue”的消息会被该消息队列接收。
具体步骤
  1.发送的时候给消息设置一个东西叫做routingkey
  2.生产者把消息发到交换机上面的时候，交换机会找一个和routingkey同名的队列把这条消息给他转发出去
3.2Topic主题交换机：一个生产者，一个交换机，两个队列，两个消费者
  TopicExchange 是比较复杂但是也比较灵活的一种路由策略，在 TopicExchange 中，Queue 通过 routingkey 绑定到 TopicExchange 上，当消息到达 TopicExchange 后，TopicExchange 根据消息的 routingkey 将消息路由到一个或者多个 Queue 上。
  1.每一个交换机都有一个主题，消息队列可以订阅不同的主题
  2.# 表示通配符，将来发送消息的时候，如果消息的 routingKey 是 xiaomi.xxx，那么这个消息就会被转发到 xiaomiNewsQueue 队列上
4.Routing:一个生产者，一个交换机，两个队列，两个消费者，与3的直连交换机相似
5.Topics：一个生产者，一个交换机，两个队列，两个消费者，生产者创建topic的exchange并且绑定到队列中，这次绑定可以通过*和#关键字，
对指定RoutingKey内容，编写时注意格式**.**.**去编写
6.RPC: 远程过程调用协议
7 Publisher Confirms

消息有效期：单条消息/队列消息
延迟队列:
  1.使用插件rabbitmq_delayed_message_exchange
  2.DLX（死信交换机）实现延迟队列：DLX（死信交换机）+TTL（消息超时时间）
发送可靠性：
  1.开启事务机制
    Spring Boot 中开启 RabbitMQ 事务机制的方式如下：
    首先需要先提供一个事务管理器,接下来，在消息生产者上面做两件事：添加事务注解并设置通信信道为事务模式,这里注意两点：
    发送消息的方法上添加 @Transactional 注解标记事务。
    调用 setChannelTransacted 方法设置为 true 开启事务模式。
  2.发送方确认机制
    根据回调函数来确认
  3.失败重试，根据回调值来重新发送信息
消费可靠性：
当消费者去消费消息的时候，可以通过指定 autoAck 参数来表示消息消费的确认方式。
当 autoAck 为 false 的时候，此时即使消费者已经收到消息了，RabbitMQ 也不会立马将消息移除，而是等待消费者显式的回复确认信号后，才会将消息打上删除标记，然后再删除。
当 autoAck 为 true 的时候，此时消息消费者就会自动把发送出去的消息设置为确认，然后将消息移除（从内存或者磁盘中），即使这些消息并没有到达消费者。
autoAck参数可以在调用basicConsume方法时设置，用于指定消费者是自动确认消息还是手动确认消息。以下是如何设置autoAck参数的两种情况：
1.自动确认（AutoAck=True）：
2.手动确认（AutoAck=False）：
当autoAck设置为false时，消费者需要在处理完消息后手动调用basicAck方法来确认消息。如果消费者处理消息失败，可以调用basicNack或basicReject方法来拒绝消息，这样消息可以被重新入队或丢弃。
channel.basicConsume(queueName, false, consumer);
在这种情况下，必须在消息处理完毕后手动调用channel.basicAck(deliveryTag, false)来确认消息.