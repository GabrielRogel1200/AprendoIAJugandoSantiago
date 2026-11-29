package cl.triskeledu.aprendoia.puntajes;
/** Evento JSON compartido por contrato, sin dependencia entre servicios. */
public record QrScoreEvent(String eventId, String playerId, String pointCode, int awardedPoints) {}
