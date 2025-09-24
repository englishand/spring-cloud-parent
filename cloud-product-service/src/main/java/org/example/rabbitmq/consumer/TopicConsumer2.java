package org.example.rabbitmq.consumer;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.example.rabbitmq.config.TopicConfig2;
import org.example.utils.RedisUtils;
import org.example.utils.SpringUtil;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * 测试消息拒收、消息确认
 */
@Slf4j
@Component
public class TopicConsumer2 {

    //配置redis的value值
    private static final String redisValue = UUID.randomUUID().toString();

    //测试当客户端收到消息时，可以选择消费这条消息，也可以选择拒绝这条消息。我们来看下拒绝的方式
    @RabbitListener(queues = TopicConfig2.queue_name)
    public void receive2(Channel channel, Message msg){
        //获取消息编号 deliveryTag。
        long deliveryTag = msg.getMessageProperties().getDeliveryTag();
        log.info("delivery tag: {}", deliveryTag);
        String msesageId = msg.getMessageProperties().getMessageId();
        log.info("msesageId: {}", msesageId);
        RedisUtils redisUtils = SpringUtil.getBean(RedisUtils.class);
        redisUtils.set(msesageId,redisValue);
        try {
            //消费的信息获取
            String s = new String(msg.getBody(), StandardCharsets.UTF_8);
            if (s.equals("hello///3")){
//                int c = 1/0;
            }
            log.info("获取的消息为：{}",s);
            //消费完成后，手动ack
            channel.basicAck(deliveryTag,false);
        } catch (IOException e) {
            //可以调用basicNack或basicReject方法来拒绝消息，这样消息可以被重新入队或丢弃。
            try {
                //手动nack
                //basicNack：这个是告诉 RabbitMQ 当前消息未被成功消费，该方法有三个参数：第一个参数表示消息的 id；
                // 第二个参数 multiple 如果为 false，表示仅拒绝当前消息的消费，
                // 如果为 true，则表示拒绝当前消息之前所有未被当前消费者确认的消息；
                // 第三个参数 requeue 含义和前面所说的一样，被拒绝的消息是否重新入队。
                channel.basicNack(deliveryTag,false,true);

                //调用 basicReject 方法拒绝消息。
                //调用 basicReject 方法时，第二个参数是 requeue，即是否重新入队。
                // 如果第二个参数为 true，则这条被拒绝的消息会重新进入到消息队列中，等待下一次被消费；
                // 如果第二个参数为 false，则这条被拒绝的消息就会被丢掉，不会有新的消费者去消费它了。
                //basicReject 方法一次只能拒绝一条消息。
//            channel.basicReject(deliveryTag,false);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
            throw new RuntimeException(e);
        }
    }


}
