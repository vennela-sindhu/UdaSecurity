package com.udacity.catpoint.service;

import com.udacity.catpoint.application.StatusListener;
import com.udacity.catpoint.image.ImageServiceInterface;
import junit.framework.TestListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import com.udacity.catpoint.data.AlarmStatus;
import com.udacity.catpoint.data.ArmingStatus;
import com.udacity.catpoint.data.Sensor;
import com.udacity.catpoint.data.SensorType;
import com.udacity.catpoint.data.SecurityRepository;
import com.udacity.catpoint.application.StatusListener;
import com.udacity.catpoint.application.*;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;



import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class SecurityServiceTest {
    @InjectMocks
    private SecurityService securityService;

    @Mock(lenient = true)
    private SecurityRepository securityRepository;

    @Mock(lenient = true)
    private ImageServiceInterface imageService;

    private Sensor testSensor;

    @BeforeEach
    void init() {
        securityService = new SecurityService(securityRepository, imageService);
        testSensor = new Sensor("Test Sensor", SensorType.DOOR);
    }

    // ===== REQUIREMENT 1 =====
    @Test
    void alarmArmedAndSensorActivated_changeStatusToPending() {
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);
        securityService.changeSensorActivationStatus(testSensor, true);
        verify(securityRepository).setAlarmStatus(AlarmStatus.PENDING_ALARM);
    }

    // ===== REQUIREMENT 2 =====
    @Test
    void alarmPendingAndSensorActivated_changeStatusToAlarm() {
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);
        securityService.changeSensorActivationStatus(testSensor, true);
        verify(securityRepository).setAlarmStatus(AlarmStatus.ALARM);
    }

    // ===== REQUIREMENT 3 =====
    @Test
    void pendingAlarmAndSensorDeactivated_returnToNoAlarm() {
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);
        testSensor.setActive(true);
        securityService.changeSensorActivationStatus(testSensor, false);
        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

    // ===== REQUIREMENT 4 =====
    @Test
    void alarmActive_changeSensorState_doesNotAffectAlarm() {
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.ALARM);
        securityService.changeSensorActivationStatus(testSensor, true);
        verify(securityRepository, never()).setAlarmStatus(any(AlarmStatus.class));
    }

    // ===== REQUIREMENT 5 =====
    @Test
    void catDetectedWhileArmedHome_setAlarmToAlarm() {
        when(imageService.imageContainsCat(any(), anyFloat())).thenReturn(true);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        securityService.processImage(new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB));
        verify(securityRepository).setAlarmStatus(AlarmStatus.ALARM);
    }

    // ===== REQUIREMENT 6 =====
    @Test
    void catNotDetectedWhileArmedHome_setAlarmToNoAlarm() {
        when(imageService.imageContainsCat(any(), anyFloat())).thenReturn(false);
        securityService.processImage(new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB));
        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

    // ===== REQUIREMENT 7 =====
    @Test
    void systemDisarmed_setAlarmToNoAlarm() {
        securityService.setArmingStatus(ArmingStatus.DISARMED);
        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

    // ===== REQUIREMENT 8 =====
    @ParameterizedTest
    @EnumSource(value = ArmingStatus.class, names = {"ARMED_HOME", "ARMED_AWAY"})
    void systemArmed_resetAllSensorsToInactive(ArmingStatus armingStatus) {
        Set<Sensor> sensors = new HashSet<>();
        for (int i = 0; i < 3; i++) {
            sensors.add(new Sensor("Sensor " + i, SensorType.DOOR));
        }
        when(securityRepository.getSensors()).thenReturn(sensors);
        securityService.setArmingStatus(armingStatus);
        sensors.forEach(sensor -> assertFalse(sensor.getActive()));
    }

    // ===== REQUIREMENT 9 =====
    @Test
    void systemArmedHomeAndCatDetected_setAlarmToAlarm() {
        when(imageService.imageContainsCat(any(), anyFloat())).thenReturn(true);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        securityService.processImage(new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB));
        verify(securityRepository).setAlarmStatus(AlarmStatus.ALARM);
    }

    // ===== REQUIREMENT 10 =====
    @Test
    void sensorActivatedWhileDisarmed_noChangeToAlarmState() {
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.DISARMED);
        securityService.changeSensorActivationStatus(testSensor, true);
        verify(securityRepository, never()).setAlarmStatus(any(AlarmStatus.class));
    }

    // ===== REQUIREMENT 11 =====
    @Test
    void sensorDeactivatedWhileActive_noChangeToAlarmState() {
        // Setup
        Sensor sensor = new Sensor("Test Sensor", SensorType.DOOR);
        sensor.setActive(true);

        // Mock repository to return a non-null AlarmStatus
        when(securityRepository.getAlarmStatus())
                .thenReturn(AlarmStatus.NO_ALARM); // Or any valid status

        // Execute
        securityService.changeSensorActivationStatus(sensor, false);

        // Verify
        verify(securityRepository, never()).setAlarmStatus(any());
    }

    @Test
    void addSensor_shouldDelegateToRepository() {
        Sensor sensor = new Sensor("Test Sensor", SensorType.WINDOW);
        securityService.addSensor(sensor);
        verify(securityRepository).addSensor(sensor);
    }

    @Test
    void removeSensor_shouldDelegateToRepository() {
        Sensor sensor = new Sensor("Test Sensor", SensorType.WINDOW);
        securityService.removeSensor(sensor);
        verify(securityRepository).removeSensor(sensor);
    }
    @Test
    void getAlarmStatus_shouldReturnRepositoryValue() {
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.ALARM);
        assertEquals(AlarmStatus.ALARM, securityService.getAlarmStatus());
    }

    @Test
    void getArmingStatus_shouldReturnRepositoryValue() {
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        assertEquals(ArmingStatus.ARMED_HOME, securityService.getArmingStatus());
    }

    @Test
    void getSensors_shouldReturnSensorSet() {
        Set<Sensor> sensors = new HashSet<>();
        sensors.add(new Sensor("Sensor 1", SensorType.DOOR));
        when(securityRepository.getSensors()).thenReturn(sensors);
        assertEquals(sensors, securityService.getSensors());
    }

    @Test
    void whenInactiveSensorActivated_shouldCallHandleSensorActivated() {
        Sensor sensor = new Sensor("sensor1", SensorType.DOOR);
        sensor.setActive(false);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);

        securityService.changeSensorActivationStatus(sensor, true);

        verify(securityRepository).updateSensor(sensor);
        // Could also verify interactions from handleSensorActivated
    }

    @Test
    void whenActiveSensorDeactivated_shouldCallHandleSensorDeactivated() {
        Sensor sensor = new Sensor("sensor2", SensorType.DOOR);
        sensor.setActive(true);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);

        securityService.changeSensorActivationStatus(sensor, false);

        verify(securityRepository).updateSensor(sensor);
        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

    @Test
    void whenSensorRemainsInactive_shouldNotCallHandlers() {
        Sensor sensor = new Sensor("sensor3", SensorType.DOOR);
        sensor.setActive(false);

        securityService.changeSensorActivationStatus(sensor, false);

        verify(securityRepository).updateSensor(sensor);
        // No alarm status change expected
    }

    @Test
    void whenSensorRemainsActive_shouldNotCallHandlers() {
        Sensor sensor = new Sensor("sensor4", SensorType.DOOR);
        sensor.setActive(true);

        securityService.changeSensorActivationStatus(sensor, true);

        verify(securityRepository).updateSensor(sensor);
    }
    @Test
    void sensorActivated_whenDisarmed_shouldDoNothing() {
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.DISARMED);
        securityService.changeSensorActivationStatus(testSensor, true);
        verify(securityRepository, never()).setAlarmStatus(any());
    }
    @Test
    void sensorActivated_whenArmedAndNoAlarm_shouldSetPendingAlarm() {
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);
        securityService.changeSensorActivationStatus(testSensor, true);
        verify(securityRepository).setAlarmStatus(AlarmStatus.PENDING_ALARM);
    }
    @Test
    void sensorActivated_whenArmedAndPendingAlarm_shouldSetAlarm() {
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);
        securityService.changeSensorActivationStatus(testSensor, true);
        verify(securityRepository).setAlarmStatus(AlarmStatus.ALARM);
    }
    @Test
    void sensorActivated_whenArmedAndAlarmActive_shouldNotChangeState() {
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.ALARM);
        securityService.changeSensorActivationStatus(testSensor, true);
        verify(securityRepository, never()).setAlarmStatus(any());
    }
    @Test
    void sensorDeactivated_whenPendingAlarm_shouldSetNoAlarm() {
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);
        testSensor.setActive(true); // Sensor was active
        securityService.changeSensorActivationStatus(testSensor, false);
        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }
    @Test
    void sensorDeactivated_whenAlarmActive_shouldSetPendingAlarm() {
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.ALARM);
        testSensor.setActive(true);
        securityService.changeSensorActivationStatus(testSensor, false);
        verify(securityRepository).setAlarmStatus(AlarmStatus.PENDING_ALARM);
    }
    @Test
    void sensorDeactivated_whenNoAlarm_shouldDoNothing() {
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);
        testSensor.setActive(true);
        securityService.changeSensorActivationStatus(testSensor, false);
        verify(securityRepository, never()).setAlarmStatus(any());
    }
    @Test
    void catDetected_whenArmedHome_shouldSetAlarm() {
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        securityService.catDetected(true);
        verify(securityRepository).setAlarmStatus(AlarmStatus.ALARM);
    }
    @ParameterizedTest
    @EnumSource(value = ArmingStatus.class, names = {"DISARMED", "ARMED_AWAY"})
    void catDetected_whenNotArmedHome_shouldSetNoAlarm(ArmingStatus status) {
        when(securityRepository.getArmingStatus()).thenReturn(status);
        securityService.catDetected(true);
        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }
    @ParameterizedTest
    @EnumSource(ArmingStatus.class)
    void catNotDetected_shouldSetNoAlarm(ArmingStatus status) {
        when(securityRepository.getArmingStatus()).thenReturn(status);
        securityService.catDetected(false);
        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }


    @Test
    void catDetected_withNoListeners_shouldNotFail() {
        securityService.catDetected(true); // No listeners added
        verify(securityRepository).setAlarmStatus(any()); // Main logic still works
    }
    }



