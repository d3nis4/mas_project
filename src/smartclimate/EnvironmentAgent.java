package smartclimate;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.Random;

public class EnvironmentAgent extends Agent {

    private double temperature = 25.0;
    private double humidity = 65.0;
    private double crowding = 7.0;

    private Random random = new Random();

    @Override
    protected void setup() {
        System.out.println("[Environment] Started.");
        System.out.println("[Environment] Initial state: " + getStateText());

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage message = receive();

                if (message != null) {
                    String content = message.getContent();

                    if (content.equals("GET_STATE")) {
                        updateNaturalChanges();

                        ACLMessage reply = message.createReply();
                        reply.setPerformative(ACLMessage.INFORM);
                        reply.setContent(temperature + ";" + humidity + ";" + crowding);
                        send(reply);

                        System.out.println("[Environment] Sent state: " + getStateText());
                    }

                    else if (content.startsWith("ACTION:")) {
                        String action = content.replace("ACTION:", "");
                        applyAction(action);

                        ACLMessage reply = message.createReply();
                        reply.setPerformative(ACLMessage.INFORM);
                        reply.setContent("ACTION_APPLIED:" + action);
                        send(reply);

                        System.out.println("[Environment] Applied action: " + action);
                        System.out.println("[Environment] New state: " + getStateText());
                    }
                } else {
                    block();
                }
            }
        });
    }

    private void updateNaturalChanges() {
        temperature += randomBetween(-0.3, 0.4);
        humidity += randomBetween(-1.0, 1.5);
        crowding += randomBetween(-0.5, 0.5);

        humidity = clamp(humidity, 20, 90);
        crowding = clamp(crowding, 0, 10);
    }

    private void applyAction(String action) {
        switch (action) {
            case "COOL":
                temperature -= 1.0;
                humidity -= 0.5;
                break;

            case "HEAT":
                temperature += 1.0;
                humidity -= 0.3;
                break;

            case "DEHUMIDIFY":
                humidity -= 4.0;
                break;

            case "VENTILATE":
                temperature -= 0.4;
                humidity -= 2.0;
                crowding -= 0.5;
                break;

            case "IDLE":
                break;

            default:
                System.out.println("[Environment] Unknown action: " + action);
        }

        temperature = clamp(temperature, 15, 35);
        humidity = clamp(humidity, 20, 90);
        crowding = clamp(crowding, 0, 10);
    }

    private String getStateText() {
        return "T=" + round(temperature)
                + "°C, H=" + round(humidity)
                + "%, crowding=" + round(crowding);
    }

    private double randomBetween(double min, double max) {
        return min + (max - min) * random.nextDouble();
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}