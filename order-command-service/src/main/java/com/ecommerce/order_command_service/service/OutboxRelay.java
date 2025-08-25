package com.ecommerce.order_command_service.service;

import com.ecommerce.order_command_service.model.OutboxEvent;
import com.ecommerce.order_command_service.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Component
@RequiredArgsConstructor
public class OutboxRelay {

    private static final Logger logger = LoggerFactory.getLogger(OutboxRelay.class);

    @Autowired
    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    private static final int BATCH_SIZE = 200;

    private String topicFor(String eventType) {
        return switch (eventType) {

            case "OrderCreated", "OrderConfirmed", "OrderCancelled" -> "order.events";
            case "PaymentAuthorizationRequested", "PaymentCaptureRequested" -> "payment.commands";
            case "PaymentAuthorized", "PaymentCaptured", "PaymentDeclined" -> "payment.events";
            case "InventoryReserveRequested" -> "inventory.commands";
            case "InventoryReserved", "InventoryOutOfStock" -> "inventory.events";
            default -> "order.events";
        };
    }

    @Scheduled(fixedDelay = 5000, initialDelay = 2000)
    @Transactional
    public void publishBatch(){
        List<OutboxEvent> batch= outboxRepository.findBatchForUpdate(BATCH_SIZE);
        if(batch.isEmpty()) {
            logger.debug("No outbox events to process");
            return;
        }

        for(OutboxEvent outboxEvent:batch)
        {
            String topic= topicFor(outboxEvent.getEventType());
            try{
                kafkaTemplate.send(topic,outboxEvent.getAggregateId(),outboxEvent.getPayload())
                        .whenComplete((result,exception)->{
                            if(exception!=null)
                            {
                                logger.warn("Publish failed for outbox id={} type={} (will retry): {}",
                                        outboxEvent.getId(), outboxEvent.getEventType(), exception.getMessage());
                            }
                            else{
                                RecordMetadata metadata=result.getRecordMetadata();
                                logger.debug("Published eventId={} type={} -> {}@{}:{}", outboxEvent.getId(),
                                        outboxEvent.getEventType(), topic, metadata.partition(), metadata.offset());
                                markAsProcessed(outboxEvent);
                            }
                        });
            }catch (Exception e)
            {
                logger.error("Unexpected error during publishing outbox id={} type={} : {}",
                        outboxEvent.getId(), outboxEvent.getEventType(), e.getMessage());
            }
        }


    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected void markAsProcessed(OutboxEvent event) {
        event.setProcessed(true);
        outboxRepository.save(event);
    }


//    public void publishBatch(){
//        List<OutboxEvent> claimedBatch = claimBatch(BATCH_SIZE);
//        if(claimedBatch.isEmpty()) {
//            logger.info("No outbox events to process");
//            return;
//        }
//
//        ExecutorService pool= Executors.newFixedThreadPool(MAX_PARALLEL_SENDS);
//        List<OutboxEvent>succeededEvents = new ArrayList<>(claimedBatch.size());
//        List<Future<?>> futures = new ArrayList<>(claimedBatch.size());
//
//        for(OutboxEvent event:claimedBatch)
//        {
//            futures.add(pool.submit(()->{
//                String topic = topicFor(event.getEventType());
//                try {
//                    RecordMetadata metadata=kafkaTemplate.send(topic, event.getAggregateId(),event.getPayload())
//                                                        .get(SEND_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)
//                                                        .getRecordMetadata();
//
//                    synchronized (succeededEvents) {
//                        succeededEvents.add(event);
//                    }
//                    logger.debug("Published eventId={} type={} -> {}@{}:{}", event.getId(),
//                            event.getEventType(), topic, metadata.partition(), metadata.offset());
//
//                } catch (Exception e) {
//                    logger.warn("Publish failed for outbox id={} type={} (will retry): {}",
//                            event.getId(), event.getEventType(), e.getMessage());
//                }
//            }));
//        }
//
//        for(Future<?> f: futures)
//        {
//            try { f.get(); } catch (Exception e) { /* ignore, already logged */ }
//        }
//        pool.shutdown();
//
//        if(!succeededEvents.isEmpty()) {
//            markProcessed(succeededEvents);
//            logger.info("Marked {} out of {} events as processed", succeededEvents.size(), claimedBatch.size());
//        }
//
//
////        for (OutboxEvent event : claimedBatch) {
////            String topic = topicFor(event.getEventType());
////            kafkaTemplate.send(topic, event.getPayload(),event.getAggregateId());
////            event.setProcessed(true);
////            outboxRepository.save(event);
////
////        }
//    }
//
//    @Transactional
//    protected List<OutboxEvent> claimBatch(int limit) {
//        return outboxRepository.findBatchForUpdate(limit);
//    }
//
//    @Transactional
//    protected void markProcessed(List<OutboxEvent> events) {
//        for (OutboxEvent e : events) {
//            e.setProcessed(true);
//        }
//        outboxRepository.saveAll(events);
//    }


}
