package user.outbox.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Outbox {
    @Id
    @Column(columnDefinition = "uuid")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;  //уникальный ID самого сообщения
    private UUID aggregateId; // ключ сообщения для кафки
    private String aggregatedType; // тип сообщения в нашем случае order
    private String eventType; //тип события сообщения
    @Builder.Default
    private Boolean process = false; //флаг, отправки сообщения в кафку
    private String payload;
    @Builder.Default
    private Instant createdAt   = Instant.now();
    @OneToMany(mappedBy = "outbox", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<ProcessedEvent> processedEvents = new LinkedHashSet<>();

}
