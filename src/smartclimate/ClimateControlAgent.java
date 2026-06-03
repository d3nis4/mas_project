package smartclimate;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;

public class ClimateControlAgent extends Agent {

    private AID environmentAgent;

    @Override
    protected void setup() {
        System.out.println("[ClimateControl] Started.");

        environmentAgent = new AID("environment", AID.ISLOCALNAME);

        addBehaviour(new TickerBehaviour(this, 2000) {
            @Override
            protected void onTick() {
                requestEnvironmentState();
            }
        });
    }

    private void requestEnvironmentState() {
        ACLMessage request = new ACLMessage(ACLMessage.REQUEST);
        request.addReceiver(environmentAgent);
        request.setContent("GET_STATE");
        send(request);

        ACLMessage response = blockingReceive(3000);

        if (response != null && response.getPerformative() == ACLMessage.INFORM) {
            String[] values = response.getContent().split(";");

            double temperature = Double.parseDouble(values[0]);
            double humidity = Double.parseDouble(values[1]);
            double crowding = Double.parseDouble(values[2]);

            System.out.println("\n[ClimateControl] Sensed environment:");
            System.out.println("[ClimateControl] Temperature = " + temperature);
            System.out.println("[ClimateControl] Humidity = " + humidity);
            System.out.println("[ClimateControl] Crowding = " + crowding);

            String action = FuzzyController.decideAction(temperature, humidity, crowding);

            System.out.println("[ClimateControl] Fuzzy decision = " + action);

            sendAction(action);
        } else {
            System.out.println("[ClimateControl] Environment did not reply.");
        }
    }

    private void sendAction(String action) {
        ACLMessage message = new ACLMessage(ACLMessage.REQUEST);
        message.addReceiver(environmentAgent);
        message.setContent("ACTION:" + action);
        send(message);

        ACLMessage reply = blockingReceive(3000);

        if (reply != null) {
            System.out.println("[ClimateControl] Environment reply: " + reply.getContent());
        }
    }
}