package cl.triskeledu.aprendoia.notificaciones;
import jakarta.persistence.*;
@Entity
@Table(name="notification_records",uniqueConstraints=@UniqueConstraint(columnNames="source_event_id"))
public class NotificationRecord {

@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
@Column(nullable=false) private String recipientId;
@Column(nullable=false) private String title;
@Column(nullable=false,length=1024) private String message;
@Column(name="source_event_id",length=36) private String sourceEventId;
protected NotificationRecord() {}
public NotificationRecord(String recipientId,String title,String message){this.recipientId=recipientId;this.title=title;this.message=message;}
public NotificationRecord(String recipientId,String title,String message,String sourceEventId){
 this(recipientId,title,message);this.sourceEventId=sourceEventId;
}
public String getSourceEventId(){return sourceEventId;}
public Long getId(){return id;}
public String getRecipientId(){return recipientId;}
public String getTitle(){return title;}
public String getMessage(){return message;}

}
