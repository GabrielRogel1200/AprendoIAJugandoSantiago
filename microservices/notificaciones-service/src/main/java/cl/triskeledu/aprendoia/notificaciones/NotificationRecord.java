package cl.triskeledu.aprendoia.notificaciones;
import jakarta.persistence.*;
@Entity
@Table(name="notification_records")
public class NotificationRecord {

@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
@Column(nullable=false) private String recipientId;
@Column(nullable=false) private String title;
@Column(nullable=false,length=1024) private String message;
protected NotificationRecord() {}
public NotificationRecord(String recipientId,String title,String message){this.recipientId=recipientId;this.title=title;this.message=message;}
public Long getId(){return id;}
public String getRecipientId(){return recipientId;}
public String getTitle(){return title;}
public String getMessage(){return message;}

}
