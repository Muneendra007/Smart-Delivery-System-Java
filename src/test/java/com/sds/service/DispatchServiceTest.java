package com.sds.service;

import com.sds.model.DeliveryAgent;
import com.sds.model.Package;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DispatchServiceTest {

    @Test
    public void testProcessDispatchPreservesFifoOrderWhenNoAgentsAvailable() {
        List<DeliveryAgent> availableAgents = new ArrayList<>();
        List<Integer> assignedOrder = new ArrayList<>();
        List<String> notifications = new ArrayList<>();

        PackageService stubPackageService = new PackageService() {
            @Override
            public boolean assignPackageToAgent(int packageId, int agentId, String location) {
                assignedOrder.add(packageId);
                return true;
            }
        };
        DeliveryAgentService stubAgentService = new DeliveryAgentService() {
            @Override
            public List<DeliveryAgent> getAvailableAgents() {
                return availableAgents;
            }
        };
        NotificationService stubNotificationService = new NotificationService() {
            @Override
            public void sendNotification(int customerId, String message) {
                notifications.add(customerId + ":" + message);
            }
        };

        DispatchService dispatchService = new DispatchService(stubPackageService, stubAgentService, stubNotificationService);

        Package first = new Package();
        first.setPackageId(101);
        first.setTrackingId("TRK101");
        first.setCustomerId(1);
        first.setSourceCity("Hyderabad");

        Package second = new Package();
        second.setPackageId(102);
        second.setTrackingId("TRK102");
        second.setCustomerId(2);
        second.setSourceCity("Bangalore");

        dispatchService.addToDispatchQueue(first);
        dispatchService.addToDispatchQueue(second);

        // No agents yet: both packages must remain queued in original FIFO order
        dispatchService.processDispatch();
        assertEquals(2, dispatchService.getQueueSize());
        assertEquals(Collections.emptyList(), assignedOrder);

        // Now add an agent and dispatch: package 101 must be assigned before 102
        DeliveryAgent agent = new DeliveryAgent();
        agent.setAgentId(7);
        agent.setFullName("Courier One");
        availableAgents.add(agent);

        dispatchService.processDispatch();
        assertEquals(0, dispatchService.getQueueSize());
        assertEquals(List.of(101, 102), assignedOrder);
        assertEquals(2, notifications.size());
    }
}
