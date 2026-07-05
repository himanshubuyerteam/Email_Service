package consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dto.EmailDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.kafka.annotation.KafkaListener;
import utils.EmailUtil;

import javax.mail.Authenticator;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import java.util.Properties;

@Component
public class SendEmailEventConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(SendEmailEventConsumer.class);

    private final ObjectMapper objectMapper;

    public SendEmailEventConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "sendEmail", groupId = "emailService")
    public void handleSendEmailEvent(String message) {
        EmailDTO emaildto;
        try {
            emaildto = objectMapper.readValue(message, EmailDTO.class);
        } catch (JsonProcessingException exception) {
            LOGGER.error("Failed to deserialize Kafka message: {}", message, exception);
            return;
        }

        String to = emaildto.getEmail();
        String subject = emaildto.getSubject();
        String body = emaildto.getBody();

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com"); //SMTP Host
        props.put("mail.smtp.port", "587"); //TLS Port
        props.put("mail.smtp.auth", "true"); //enable authentication
        props.put("mail.smtp.starttls.enable", "true"); //enable STARTTLS

        //create Authenticator object to pass in Session.getInstance argument
        Authenticator auth = new Authenticator() {
            //override the getPasswordAuthentication method
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication("kafkaemailsvc@gmail.com", "psuh jouo wpum xnjr");
            }
        };
        Session session = Session.getInstance(props, auth);

        LOGGER.info("Consumed email event for recipient {}", to);
        EmailUtil.sendEmail(session, to, subject, body);
    }

}
