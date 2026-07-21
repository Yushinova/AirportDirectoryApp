package org.top.airportdirectoryapp.memory;

import org.springframework.stereotype.Component;
import org.top.airportdirectoryapp.storage.AirportDbEntity;
import org.top.airportdirectoryapp.storage.AirportRepository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class AirportCache {

    private final AirportRepository airportRepository;
    private final ConcurrentMap<String, AirportDbEntity> cache = new ConcurrentHashMap<>();

    public AirportCache(AirportRepository airportRepository) {
        this.airportRepository = airportRepository;
    }

    public Optional<AirportDbEntity> findByCode(String code) {
        //быстрая проверка до блокировки
        AirportDbEntity cached = cache.get(code);
        if (cached != null) {
            return Optional.of(cached);
        }

        return Optional.ofNullable(
                //атомарная операция (только один поток может работать с этим кодом,
                //другие потоки с этим ключом блокируются)
                //null не попадает в ConcurrentHashMap
                cache.computeIfAbsent(code, key -> airportRepository.findByCode(key).orElse(null)));
    }

    //инвалидация кэша: удаляем аэропорт из кэша при изменении/удалении
    public void invalidate(String code) {
        cache.remove(code);
    }

}
