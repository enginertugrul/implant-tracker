package com.avalansheee.patient_reminder_logger.service.unit;

import com.avalansheee.patient_reminder_logger.exceptions.DuplicatePatientException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientViewDTO;
import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import com.avalansheee.patient_reminder_logger.repository.patient.IPatientRepository;
import com.avalansheee.patient_reminder_logger.service.patient.PatientServiceImpl;
import com.avalansheee.patient_reminder_logger.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatException;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatNoException;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PatientServiceImplTest {

    @Mock
    private EntityManagerFactory emfMock;

    @Mock
    private EntityManager emMock;

    @Mock
    private EntityTransaction txMock;

    @Mock
    private IPatientRepository repoMock;

    @InjectMocks
    private PatientServiceImpl underTest;

    private final PatientFormDTO defaultPatientFormDTO = new PatientFormDTO("12345678912","John Doe","1234567890");
    private final Patient defaultPatient = new Patient("12345678912","John Doe","1234567890");


    @BeforeEach
    void setUp() {
        lenient().when(emfMock.createEntityManager()).thenReturn(emMock);
        lenient().when(emMock.getTransaction()).thenReturn(txMock);
    }



    @Test
    @DisplayName("create() successfully inserts")
    void create_shouldSuccessful() {

        doNothing().when(repoMock).save(any(Patient.class),eq(emMock));
        assertThatNoException().isThrownBy(()-> underTest.createPatient(defaultPatientFormDTO));

        verify(txMock).begin();
        verify(txMock).commit();

    }


    @Test
    @DisplayName("create() throws DuplicatePatientException and rolls back tx when unique citizen number already exists")
    void create_shouldThrowDupException() {

        try(MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            doThrow(ConstraintViolationException.class).when(repoMock).save(any(Patient.class),eq(emMock));
            assertThatException().isThrownBy( ()-> underTest.createPatient(defaultPatientFormDTO))
                    .isExactlyInstanceOf(DuplicatePatientException.class)
                    .withMessage("TC kimlik numarası: ` " + defaultPatientFormDTO.getCitizenNumber() + " ` zaten kayıtlı.");
            jpaUtilMock.verify(()-> JPAUtil.rollBackTransaction(txMock),times(1));
        }

        verify(txMock).begin();
        verify(txMock,never()).commit();

    }


    @Test
    @DisplayName("create() throws ServiceException when unexpected exception occurs.")
    void create_ShouldThrowServiceException() {

        doThrow(new RuntimeException()).when(repoMock).save(any(Patient.class),eq(emMock));

        try(MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            assertThatException().isThrownBy( ()-> underTest.createPatient(defaultPatientFormDTO))
                    .isExactlyInstanceOf(ServiceException.class)
                    .withMessage("Hasta kaydedilirken teknik bir problem meydana geldi. Tekrar etmesi halinde yazılım sağlayıcınıza danışınız.");
            jpaUtilMock.verify(()-> JPAUtil.rollBackTransaction(txMock),times(1));
            verify(txMock).begin();
            verify(txMock,never()).commit();
        }

    }



    @Test
    @DisplayName("delete() successful")
    void delete_successful() {

        when(repoMock.findByCitizenNumLazily(anyLong(),eq(emMock))).thenReturn(defaultPatient);
        doNothing().when(repoMock).delete(eq(defaultPatient),eq(emMock));
        assertThatNoException().isThrownBy(() -> underTest.deletePatient( Long.parseLong(defaultPatientFormDTO.getCitizenNumber() )));
        verify(txMock).begin();
        verify(txMock).commit();
    }


    @Test
    @DisplayName("delete() throws ServiceException when unexpected exception occurs.")
    void delete_ShouldThrowServiceException() {

        doThrow(new RuntimeException()).when(repoMock).delete(eq(defaultPatient),eq(emMock));

        try(MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            assertThatException().isThrownBy( ()->  underTest.deletePatient(Long.parseLong(defaultPatientFormDTO.getCitizenNumber() )))
                    .isExactlyInstanceOf(ServiceException.class)
                    .withMessage("Hasta silinirken teknik bir problem meydana geldi. Tekrar etmesi halinde yazılım sağlayıcınıza danışınız.");

            jpaUtilMock.verify( ()-> JPAUtil.rollBackTransaction(txMock),times(1));
            verify(txMock).begin();
            verify(txMock,never()).commit();
        }

    }


    @Test
    @DisplayName("update() successfully updates the Patient entity")
    void update_successful() {

        long prevCitizenNumber = 12345678910L;
        Patient patientSpy = spy(defaultPatient);

        when(repoMock.findByCitizenNumLazily(eq(prevCitizenNumber),eq(emMock))).thenReturn(patientSpy);

        assertThatNoException().isThrownBy( ()-> underTest.updatePatient(defaultPatientFormDTO,prevCitizenNumber));

        verify(patientSpy,atLeastOnce()).changePatientInfo(anyString(),anyString(),anyString());
        verify(txMock).begin();
        verify(txMock).commit();
    }


    @Test
    @DisplayName("update() throws ServiceException when unexpected exception occurs.")
    void update_ShouldThrowServiceException() {

        doThrow(new RuntimeException()).when(repoMock).findByCitizenNumLazily(anyLong(),eq(emMock));

        try(MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
            assertThatException().isThrownBy( ()->  underTest.updatePatient(defaultPatientFormDTO,1234L))
                    .isExactlyInstanceOf(ServiceException.class)
                    .withMessage("Hasta güncelleme işlemi esnasında teknik bir problem meydana geldi. Tekrar etmesi halinde yazılım sağlayıcınıza danışınız.");

            jpaUtilMock.verify( ()-> JPAUtil.rollBackTransaction(txMock),times(1));
            verify(txMock).begin();
            verify(txMock,never()).commit();
        }

    }




    @Test
    @DisplayName("getNumberOfPatients() successfully returns a long value")
    void getNumberOfPatients_successful() {
        when(repoMock.count(eq(emMock))).thenReturn(21L);
        assertThat(underTest.getNumberOfPatients()).isEqualTo(21L);
    }



    @Test
    @DisplayName("getNumberOfPatients() throws ServiceException when unexpected exception occurs.")
    void getNumberOfPatients_ShouldThrowServiceException() {

        doThrow(new RuntimeException()).when(repoMock).count(eq(emMock));
        assertThatException().isThrownBy(()->underTest.getNumberOfPatients())
                .isExactlyInstanceOf(ServiceException.class)
                .withMessage("Hasta sayısı yüklenirken teknik bir problem meydana geldi. Tekrar etmesi halinde yazılım sağlayıcınıza danışınız.");

    }


    @Test
    @DisplayName("getSearchResultCountForPagination() returns expected (long) searchCount.")
    void count_successful() {

        assertThat(underTest.getSearchResultCountForPagination("as",false))
                .isEqualTo(0L); // search.length() is less than 3, that should return 0

        long searchResultCount = 12L;

        when(repoMock.countSearchResults(anyString(),anyString(),eq(emMock))).thenReturn(searchResultCount);
        assertThat(underTest.getSearchResultCountForPagination("asdf",true))
                .isEqualTo(searchResultCount);

    }

    @Test
    @DisplayName("getSearchResultsCountForPagination() throws ServiceException when unexpected exception occurs.")
    void count_ShouldThrowServiceException() {

        doThrow(new RuntimeException()).when(repoMock).countSearchResults(anyString(),anyString(),eq(emMock));

        assertThatException().isThrownBy(()->underTest.getSearchResultCountForPagination("asd",false))
                .isExactlyInstanceOf(ServiceException.class)
                .withMessage("Hasta arama sonuçları sayılırken teknik bir problem meydana geldi. Tekrar etmesi halinde yazılım sağlayıcınıza danışınız.");

    }


    @Test
    @DisplayName("search() successfully returns a list of PatientViewDTO's")
    void search_successful() {

        // Patient defaultPatient = new Patient("12345678912","John Doe","1234567890");
        when(repoMock.findByFieldPaginated(anyInt(),anyInt(),anyString(),anyString(),eq(emMock))).thenReturn(List.of(defaultPatient));

        List<PatientViewDTO> resultList = underTest.search(0,4,"John",true);
        assertThat(resultList.size()).isEqualTo(1);

        PatientViewDTO foundDTO = resultList.get(0);
        assertThat(foundDTO.getFullName()).isEqualTo(defaultPatient.getFullName());
        assertThat(foundDTO.getCitizenNumber()).isEqualTo(defaultPatient.getCitizenNumber());
        assertThat(foundDTO.getPhoneNumber()).isEqualTo(defaultPatient.getPhoneNumber());

    }

    @Test
    @DisplayName("search() throws ServiceException when unexpected exception occurs.")
    void search_shouldThrowServiceException() {

        when(repoMock.findByFieldPaginated(anyInt(), anyInt(), anyString(), anyString(), eq(emMock)))
                .thenThrow(new RuntimeException());

        assertThatException().isThrownBy(()->underTest.search(4,4,"qwe",false))
                .isExactlyInstanceOf(ServiceException.class)
                .withMessage("Hasta arama sonuçları yüklenirken teknik bir problem meydana geldi. Tekrar etmesi halinde yazılım sağlayıcınıza danışınız.");

    }






    @Test
    @DisplayName("getPatientId() successfully returns an integer value")
    void getPatientId_successful() {

        try {
            Field idField = Patient.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(defaultPatient,3);
        }catch (IllegalAccessException |NoSuchFieldException e){
            throw new RuntimeException();
        }

        when(repoMock.findByCitizenNumLazily(anyLong(),eq(emMock))).thenReturn(defaultPatient);
        assertThat(underTest.getPatientId(defaultPatient.getCitizenNumber())).isEqualTo(3);

    }


    @Test
    @DisplayName("getPatientId() throws ServiceException when unexpected exception occurs")
    void  getPatientId_shouldThrowServiceException() {

        doThrow(new RuntimeException()).when(repoMock).findByCitizenNumLazily(anyLong(),eq(emMock));
        assertThatException().isThrownBy(()->underTest.getPatientId(defaultPatient.getCitizenNumber()))
                .isExactlyInstanceOf(ServiceException.class)
                .withMessage("Hasta yüklenirken teknik bir problem meydana geldi. Tekrar etmesi halinde yazılım sağlayıcınıza danışınız.");


    }




























}
