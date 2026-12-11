package com.sds.service;

import com.sds.model.DeliveryAgent;
import com.sds.model.Package;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class DispatchService {

    private final Queue<Package> dispatchQueue = new LinkedList<>();
    private final PackageService packageService;
    private final DeliveryAgentService agentService;
    private final NotificationService notificationService;

    public DispatchService(PackageService packageService, DeliveryAgentService agentService, NotificationService notificationService) {
        this.packageService = packageService;
        this.agentService = agentService;
        this.notificationService = notificationService;
    }

    public void addToDispatchQueue(Package pkg) {
        if (pkg == null) {
            return;
        }
        dispatchQueue.add(pkg);
        System.out.println("Package " + pkg.getPackageId() + " added to dispatch queue.");
    }

    public int getQueueSize() {
        return dispatchQueue.size();
    }

    public void processDispatch() {
        if (dispatchQueue.isEmpty()) {
            System.out.println("Dispatch queue is empty.");
            return;
        }

        while (!dispatchQueue.isEmpty()) {
            Package nextPkg = dispatchQueue.peek();
            List<DeliveryAgent> agents = agentService.getAvailableAgents();

            if (agents.isEmpty()) {
                System.out.println("No available agents for dispatching package " + nextPkg.getPackageId());
                break;
            }

            DeliveryAgent agent = agents.get(0);
            dispatchQueue.poll();

            boolean success = packageService.assignPackageToAgent(nextPkg.getPackageId(), agent.getAgentId(), nextPkg.getSourceCity());
            if (success) {
                System.out.println("Assigned Package " + nextPkg.getTrackingId() + " to Agent " + agent.getFullName());
                notificationService.sendNotification(
                        nextPkg.getCustomerId(),
                        "Your package has been assigned to " + agent.getFullName() + " and dispatched!"
                );
            } else {
                System.out.println("Failed to dispatch package " + nextPkg.getPackageId());
            }
        }
    }
}
