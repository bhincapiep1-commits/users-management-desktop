package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import java.nio.file.Path;

public interface EmailSenderPort {

  void send(EmailDestinationModel destination);

  void sendWithAttachment(EmailDestinationModel destination, Path attachmentPath);
}