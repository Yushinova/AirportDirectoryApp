package org.top.airportdirectoryapp.memory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.top.airportdirectoryapp.model.Airport;
import org.top.airportdirectoryapp.model.AirportScenario;
import org.top.airportdirectoryapp.model.AirportStorage;
import org.top.airportdirectoryapp.storage.AirportDbEntity;
import org.top.airportdirectoryapp.storage.AirportRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AirportCacheTest {
    private AirportRepository mockRepository;
    private AirportCache airportCache;

    @BeforeEach
    public void setUp() {
        mockRepository = Mockito.mock(AirportRepository.class, invocation -> {
            throw new UnsupportedOperationException(invocation.getMethod().getName());
        });
        Airport airport = new Airport("RND", "", 2);
        AirportDbEntity airportDb = new AirportDbEntity(airport);
        Mockito.doReturn(Optional.of(airportDb)).when(mockRepository).findByCode("RND");

        airportCache = new AirportCache(mockRepository);
    }

    @Test
    void findByCodeTest() {
        //первый вызов из бд (аэропорт должен зайти в кэш)
        Optional<AirportDbEntity> res1 = airportCache.findByCode("RND");

        //второй вызов из кэша аэропорт должен быть в кэше
        Optional<AirportDbEntity> res2 = airportCache.findByCode("RND");
        assertTrue(res2.isPresent());

        //проверяем что метод вызван 1 раз
        verify(mockRepository, times(1)).findByCode("RND");
    }

    @Test
    void invalidateTest() {
       //первый вызов из бд (аэропорт должен зайти в кэш)
        Optional<AirportDbEntity> res1 = airportCache.findByCode("RND");
        //удаляем из кэш
        airportCache.invalidate("RND");
        //еще раз получаем
        Optional<AirportDbEntity> res2 = airportCache.findByCode("RND");
        //происходит оба раза обращение к базе данных, значит из кэша он был удален
        verify(mockRepository, times(2)).findByCode("RND");
    }

}