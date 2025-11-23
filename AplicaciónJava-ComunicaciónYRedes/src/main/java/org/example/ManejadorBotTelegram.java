package org.example;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import java.util.ArrayList;
import java.util.List;

public class ManejadorBotTelegram extends TelegramLongPollingBot {

    private final String TOKEN_BOT = "8461795463:AAHCxAFr3DMmOPEEWbEo_HVQ96mhFWgXGfQ"; // mejor: variable de entorno
    private final String NOMBRE_BOT = "Tortugometro_bot"; // opcional
    private final MqttClient CLIENTEMQTT;

    public ManejadorBotTelegram(MqttClient CLIENTEMQTT) {
        this.CLIENTEMQTT = CLIENTEMQTT;
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(this);
            System.out.println("Telegram bot registrado.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // público para notificaciones desde Main (o callback MQTT)
    public void enviarMensaje(String chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        try {
            execute(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void publicado(String payload) {
        try {
            MqttMessage msg = new MqttMessage(payload.getBytes());
            CLIENTEMQTT.publish("ClaseRedes/Grupo1/Led", msg);
            System.out.println("Publicado Led: " + payload);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public String getBotUsername() {
        return NOMBRE_BOT != null ? NOMBRE_BOT : "Tortugometro_bot";
    }

    @Override
    public String getBotToken() {
        return TOKEN_BOT;
    }

    @Override
    public void onUpdateReceived(Update update) {
        Message m = update.getMessage();
        // 1) manejar botones inline (CallbackQuery)
        if (update.hasCallbackQuery()) {
            CallbackQuery cq = update.getCallbackQuery();
            String data = cq.getData();
            String callbackId = cq.getId();

            if ("LED_ON".equals(data)) {
                publicado("ON");
                String chatId = cq.getMessage().getChatId().toString();
                enviarMensaje(chatId, "Mira al Tortugometro rapido!! el led se enciende pocos segundos");
                callbackRespuesta(callbackId, "💡 LED encendido");
            } else if ("STATUS".equals(data)) {
                String chatId = cq.getMessage().getChatId().toString();
                String texto = "📊 Estado actual:\n" +
                        "Luz: " + Main.luzSensorBot + "\n" +
                        "Temperatura: " + Main.temperaturaBot + "°C\n" +
                        "Humedad: " + Main.humedadBot + "%";
                enviarMensaje(chatId, texto);
                callbackRespuesta(callbackId, "Mostrando estado");
            } else {
                callbackRespuesta(callbackId, "Acción desconocida");
            }

            return;
        }

        // 2) manejar mensajes de texto (evitar NPE)
        if (update.hasMessage() && update.getMessage().hasText()) {
            String text = m.getText().trim();
            String textLower = text.toLowerCase();
            System.out.println("Recibido mensaje: " + text);

            String[] parts = textLower.split("\\s+");
            String cmd = parts.length > 0 ? parts[0] : "";

            try {
                switch (cmd) {
                    case "/start":
                        SendMessage start = new SendMessage();
                        start.setChatId(m.getChatId().toString());
                        start.setText("🤖 ¡Hola!, soy " + this.NOMBRE_BOT + ". Usa los botones para interactuar con el Tortugometro");

                        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
                        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

                        List<InlineKeyboardButton> row1 = new ArrayList<>();

                        InlineKeyboardButton btnOn = new InlineKeyboardButton();
                        btnOn.setText("Encender LED");
                        btnOn.setCallbackData("LED_ON");

                        InlineKeyboardButton btnStatus = new InlineKeyboardButton();
                        btnStatus.setText("Status");
                        btnStatus.setCallbackData("STATUS");

                        row1.add(btnOn);
                        row1.add(btnStatus);

                        rows.add(row1);
                        markup.setKeyboard(rows);

                        start.setReplyMarkup(markup);
                        execute(start);
                        break;

                    default:
                        enviarMensaje(m.getChatId().toString(), "❓ Comando no reconocido. Pulsa /start para ver los botones");
                }
            } catch (Exception e) {
                e.printStackTrace();
                enviarMensaje(m.getChatId().toString(), "Error interno: " + e.getMessage());
            }
        }
    }

    private void callbackRespuesta(String callbackId, String text) {
        try {
            AnswerCallbackQuery answer = new AnswerCallbackQuery();
            answer.setCallbackQueryId(callbackId);
            answer.setText(text);
            execute(answer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}