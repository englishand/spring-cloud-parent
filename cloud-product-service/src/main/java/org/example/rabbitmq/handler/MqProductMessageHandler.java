package org.example.rabbitmq.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.val;
import org.example.annotation.MqCacheListener;
import org.example.entity.CacheProductMessage;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 消息处理器（核心实现）
 * 这里是使用@MqCacheListener(value = "add")模式接收消息
 */
@Component
public class MqProductMessageHandler {

    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private ObjectMapper objectMapper;

    private final Map<String, Method> listenerMethods = new ConcurrentHashMap<>();
    private final Map<String,Object> listenerBeans = new ConcurrentHashMap<>();

    /**
     * 初始化时扫描所有带有 @MqCacheListener 注解的方法
     */
    @PostConstruct
    public void init(){
        String[] beanNames = applicationContext.getBeanNamesForType(MqCacheListener.class);
        for (String beanName : beanNames) {
            Object bean = applicationContext.getBean(beanName);
            scanMethodsInBean(bean,beanName);
        }
    }

    public void scanMethodsInBean(Object bean,String beanName) {
        Class<?> clazz = bean.getClass();
        for (Method method : clazz.getDeclaredMethods()) {
            MqCacheListener annotation = method.getAnnotation(MqCacheListener.class);
            if(annotation != null){
                String operationType = annotation.value();//获取注解的值，如："add"
                listenerMethods.put(operationType,method);
                listenerBeans.put(operationType,bean);
                System.out.println("注册MQ监听器，操作类型："+operationType+"'->"+beanName+"."+method.getName());
            }
        }
    }

    @RabbitListener(queues = "myQueue02")
    public void handleCacheProductMessage(Message message){
        try {
            //转换消息为CacheProductMessage
            String messageBody = new String(message.getBody(), StandardCharsets.UTF_8);
            val cacheProductMessage = objectMapper.readValue(messageBody, CacheProductMessage.class);
            String operation = cacheProductMessage.getOperation();
            Object data = cacheProductMessage.getData();
            System.out.println("接收到的消息类型："+operation+"'->"+cacheProductMessage.getData());
            //根据操作类型找到对应的监听方法
            Method method = listenerMethods.get(operation);
            Object bean = listenerBeans.get(operation);
            if (method != null && bean != null) {
                method.setAccessible(true);
                //根据方法参数类型调用
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (parameterTypes.length == 1) {
                    if (parameterTypes[0] == CacheProductMessage.class) {
                        method.invoke(bean,data);
                    } else if (parameterTypes[0] == String.class) {
                        method.invoke(bean,data.toString());
                    }else {
                        //尝试将数据转换为方法参数类型
                        Object paramValue = objectMapper.convertValue(data,parameterTypes[0]);
                        method.invoke(bean,paramValue);
                    }
                    System.out.println("成功调用监听器方法："+method.getName()+"'->"+cacheProductMessage.getData());
                }
            }else {
                System.out.println("未找到操作类型"+operation+"的监听器");
            }
        }catch (Exception e){
            System.out.println("处理消息失败"+e.getMessage());
            e.printStackTrace();
        }
    }
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
