package org.example;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;

public class Main {
    public static int luzSensorBot = 0;
    public static float temperaturaBot = 0;
    public static float humedadBot = 0;

    public static void main(String[] args) {
        String broker = "tcp://broker.emqx.io:1883";
        String clientId = "cliente123";
        String topic = "ClaseRedes/Grupo1/Led";
        String luzTopic = "ClaseRedes/Grupo1/Luz";
        String temperaturaTopic = "ClaseRedes/Grupo1/Temperatura";
        String humedadTopic = "ClaseRedes/Grupo1/Humedad";

        int subQos = 1;
        int pubQos = 1;
        String msg = "YGYFTUFTYH";

        try {
            MqttClient client = new MqttClient(broker, clientId);
            MqttConnectOptions options = new MqttConnectOptions();
            client.connect(options);

            ManejadorBotTelegram botHandler = new ManejadorBotTelegram(client);

            if (client.isConnected()) {
                client.setCallback(new MqttCallback() {
                    public void messageArrived(String topic, MqttMessage message) throws Exception {
                        //System.out.println("topic: " + topic);
                        //System.out.println("qos: " + message.getQos());
                        //System.out.println("message content: " + new String(message.getPayload()));

                        String payload = new String(message.getPayload());

                        switch (topic) {
                            case "ClaseRedes/Grupo1/Luz":
                                System.out.println("Message (Luz): " + payload);
                                int luzSensor = Integer.parseInt(payload);
                                luzSensorBot = luzSensor;

                                    if (luzSensor < 20) {
                                        String msj = "ON";
                                        MqttMessage respuesta = new MqttMessage(msj.getBytes());
                                        client.publish("ClaseRedes/Grupo1/Led", respuesta);

                                        //botHandler.enviarMensaje("Luz baja detectada: " + luzSensor + " -> LED ON");
                                    } else {
                                        String msj = "OFF";
                                        MqttMessage respuesta = new MqttMessage(msj.getBytes());
                                        client.publish("ClaseRedes/Grupo1/Led", respuesta);
                                        //botHandler.enviarMensaje("Luz: " + luzSensor + " -> LED OFF");
                                    }

                                break;

                            case "ClaseRedes/Grupo1/Temperatura":
                                System.out.println("Message (Temperatura): " + payload);
                                float temperaturaSensor = Float.parseFloat(payload);
                                temperaturaBot = temperaturaSensor;

                                if (temperaturaSensor > 25.00) {
                                    String msj = "SAD";
                                    MqttMessage respuesta = new MqttMessage(msj.getBytes());
                                    client.publish("ClaseRedes/Grupo1/Led", respuesta);
                                } else {
                                    String msj = "HAPPY";
                                    MqttMessage respuesta = new MqttMessage(msj.getBytes());
                                    client.publish("ClaseRedes/Grupo1/Led", respuesta);
                                }

                                break;

                            case "ClaseRedes/Grupo1/Humedad":
                                System.out.println("Message (Humedad): " + payload);
                                float humedadSensor = Float.parseFloat(payload);
                                humedadBot = humedadSensor;

                                if (humedadSensor > 65.00) {
                                    String msj = "HOT";
                                    MqttMessage respuesta = new MqttMessage(msj.getBytes());
                                    client.publish("ClaseRedes/Grupo1/Led", respuesta);
                                } else {
                                    String msj = "COLD";
                                    MqttMessage respuesta = new MqttMessage(msj.getBytes());
                                    client.publish("ClaseRedes/Grupo1/Led", respuesta);
                                }

                                break;

                            default:
                                System.out.println("topic: " + topic);
                                System.out.println("qos: " + message.getQos());
                                System.out.println("message: " + payload);
                                break;

                        }

                    }

                    public void connectionLost(Throwable cause) {
                        System.out.println("connectionLost: " + cause.getMessage());
                    }

                    public void deliveryComplete(IMqttDeliveryToken token) {
                        System.out.println("deliveryComplete: " + token.isComplete());
                    }
                });

                client.subscribe(topic, subQos);
                client.subscribe(luzTopic, subQos);
                client.subscribe(temperaturaTopic, subQos);
                client.subscribe(humedadTopic, subQos);

                MqttMessage message = new MqttMessage(msg.getBytes());
                message.setQos(pubQos);
                client.publish(topic, message);
            }

            //client.disconnect();
            //client.close();

        } catch (MqttException e) {
            e.printStackTrace();
        }
    }
}

