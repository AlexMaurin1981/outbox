package user;

import org.springframework.stereotype.Service;

@Service
@RequaredArgsConstructor
class RestClient {
//ходои по ip  нет ретрай, тайм аут, джитер , CuircutBreaker
    // перехват ошибок
    //аутбокс паттерн
    private final RestTemplate restTemplate;
    private final DbService petDbService;
    private final AuditRepository auditRepository;

    @Transactional
    void doWork(String petDto) {
        auditRepository.save(obj);
        var obj = restTemplate.postForObject(dto); // обращение во внешний государственный сервис
        petDbService.saveObj(obj);

    }


}
