package cl.triskeledu.aprendoia.puntajes;
import jakarta.persistence.*;
@Entity
@Table(name="score_records",uniqueConstraints=@UniqueConstraint(columnNames={"player_id","point_code"}))
public class ScoreRecord {

@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
@Column(name="player_id",nullable=false) private String playerId;
@Column(name="point_code",nullable=false) private String pointCode;
private int awardedPoints;
protected ScoreRecord() {}
public ScoreRecord(String playerId,String pointCode,int awardedPoints){this.playerId=playerId;this.pointCode=pointCode;this.awardedPoints=awardedPoints;}
public Long getId(){return id;}
public String getPlayerId(){return playerId;}
public String getPointCode(){return pointCode;}
public int getAwardedPoints(){return awardedPoints;}

}
