import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import ru.netology.patient.entity.BloodPressure;
import ru.netology.patient.entity.HealthInfo;
import ru.netology.patient.entity.PatientInfo;
import ru.netology.patient.repository.PatientInfoFileRepository;
import ru.netology.patient.service.alert.SendAlertService;
import ru.netology.patient.service.medical.MedicalService;
import ru.netology.patient.service.medical.MedicalServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MedicalServiceImplTest {

    private final String patientId = "1-2-3-4";
    private final BigDecimal patientNormalTemperature = new BigDecimal("36.6");
    private final BloodPressure patientNormalBloodPressure = new BloodPressure(120, 80);
    private final PatientInfo patientInfo = new PatientInfo(patientId, "Виталий", "Захаров",
            LocalDate.of(1987, 12, 14), new HealthInfo(patientNormalTemperature, patientNormalBloodPressure));
    private final String message = "Warning, patient with id: " + patientId + ", need help";
    private final PatientInfoFileRepository patientInfoFileRepositoryMock = Mockito.mock(PatientInfoFileRepository.class);
    private final SendAlertService sendAlertServiceMock = Mockito.mock(SendAlertService.class);
    private final MedicalService medicalService = new MedicalServiceImpl(patientInfoFileRepositoryMock, sendAlertServiceMock);
    private final ArgumentCaptor<String> argumentCaptor = ArgumentCaptor.forClass(String.class);

    @BeforeEach
    void setUp() {
        Mockito.when(patientInfoFileRepositoryMock.getById(patientId)).thenReturn(patientInfo);
    }

    @Test
    public void testCheckBloodPressure() {
        medicalService.checkBloodPressure(patientId, new BloodPressure(150, 90));
        Mockito.verify(sendAlertServiceMock).send(argumentCaptor.capture());
        assertEquals(argumentCaptor.getValue(), message);
        Mockito.verify(sendAlertServiceMock, Mockito.only()).send(message);
    }

    @Test
    void testCheckTemperature() {
        medicalService.checkTemperature(patientId, new BigDecimal("35.0"));
        Mockito.verify(sendAlertServiceMock).send(argumentCaptor.capture());
        assertEquals(argumentCaptor.getValue(), message);
        Mockito.verify(sendAlertServiceMock, Mockito.only()).send(message);
    }

    @Test
    void testCheckBloodPressureNormal() {
        medicalService.checkBloodPressure(patientId, patientNormalBloodPressure);
        Mockito.verify(sendAlertServiceMock, Mockito.never()).send(message);
    }

    @Test
    void testCheckTemperatureNormal() {
        medicalService.checkTemperature(patientId, patientNormalTemperature);
        Mockito.verify(sendAlertServiceMock, Mockito.never()).send(message);
    }
}
