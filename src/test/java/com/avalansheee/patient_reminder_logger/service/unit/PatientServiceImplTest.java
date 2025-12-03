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
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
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


    @Nested
    @DisplayName("Patient Creation Tests")
    class PatientCreationTests {

        @Test
        @DisplayName("Should create Patient when valid input is provided")
        void create_whenValidInput_thenPatientIsCreated() {

            doNothing().when(repoMock).save(any(Patient.class),eq(emMock));

            ArgumentCaptor<Patient> patientCaptor = ArgumentCaptor.forClass(Patient.class);

            underTest.createPatient(defaultPatientFormDTO);

            verify(emfMock).createEntityManager();
            verify(repoMock).save(patientCaptor.capture(),eq(emMock));


            Patient capturedPatient = patientCaptor.getValue();

            assertThat(capturedPatient.getFullName()).isEqualTo(defaultPatientFormDTO.getFullName());
            assertThat(capturedPatient.getCitizenNumber()).isEqualTo(Long.parseLong(defaultPatientFormDTO.getCitizenNumber()));
            assertThat(capturedPatient.getPhoneNumber()).isEqualTo(Long.parseLong(defaultPatientFormDTO.getPhoneNumber()));

            verify(txMock).begin();
            verify(txMock).commit();
            verify(emMock).close();
        }


        @Test
        @DisplayName("Should throw DuplicatePatientException and rolls back tx when unique citizen number already exists")
        void create_whenCitizenNumberExists_thenThrowsDuplicateException() {

            doThrow(ConstraintViolationException.class).when(repoMock).save(any(Patient.class), eq(emMock));

                assertThatExceptionOfType(DuplicatePatientException.class)
                        .isThrownBy(() -> underTest.createPatient(defaultPatientFormDTO))
                        .withMessageContaining("TC kimlik numarası: `");

                verify(txMock).begin();
                verify(txMock, never()).commit();
                verify(emMock).close();


        }


        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during createPatient()")
        void create_whenUnexpected_thenThrowsServiceException() {

            doThrow(new RuntimeException()).when(repoMock).save(any(Patient.class),eq(emMock));

            try(MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {

                assertThatExceptionOfType(ServiceException.class)
                        .isThrownBy( ()-> underTest.createPatient(defaultPatientFormDTO))
                        .withMessageContaining("Hasta kaydedilirken");

                jpaUtilMock.verify(()-> JPAUtil.rollBackTransaction(txMock),times(1));
                verify(txMock).begin();
                verify(txMock,never()).commit();
                verify(emMock).close();
            }

        }

    }





    @Nested
    @DisplayName("Patient Deletion Tests")
    class PatientDeletionTests {


        @Test
        @DisplayName("Should successfully delete the Patient when Patient exists")
        void delete_whenPatientExists_thenPatientIsDeleted() {

            when(repoMock.findByCitizenNumLazily(anyLong(),eq(emMock))).thenReturn(defaultPatient);
            doNothing().when(repoMock).delete(eq(defaultPatient),eq(emMock));
            underTest.deletePatient( Long.parseLong(defaultPatientFormDTO.getCitizenNumber() ));

            verify(emfMock).createEntityManager();
            verify(repoMock).delete(eq(defaultPatient),eq(emMock));
            verify(txMock).begin();
            verify(txMock).commit();
            verify(emMock).close();
        }


        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during deletePatient()")
        void delete_whenUnexpected_thenThrowsServiceException() {

            when(repoMock.findByCitizenNumLazily(anyLong(),eq(emMock))).thenReturn(defaultPatient);
            doThrow(new RuntimeException()).when(repoMock).delete(eq(defaultPatient),eq(emMock));

            try(MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {

                assertThatExceptionOfType(ServiceException.class)
                        .isThrownBy( ()->  underTest.deletePatient(Long.parseLong(defaultPatientFormDTO.getCitizenNumber() )))
                        .withMessageContaining("Hasta silinirken");

                jpaUtilMock.verify( ()-> JPAUtil.rollBackTransaction(txMock),times(1));
                verify(txMock).begin();
                verify(txMock,never()).commit();
                verify(emMock).close();
            }

        }



    }




    @Nested
    @DisplayName("Patient Update Tests")
    class PatientUpdateTests {



        @Test
        @DisplayName("Should successfully updates the Patient entity when valid input is provided")
        void update_whenValidInput_thenPatientIsUpdated() {


            // Given
            long prevCitizenNumber = 12345678901L;
            Patient patientSpy = spy( new Patient(Long.toString(prevCitizenNumber),"Will Smith","1234567890"));

            // When
            when(repoMock.findByCitizenNumLazily(eq(prevCitizenNumber),eq(emMock))).thenReturn(patientSpy);
            ArgumentCaptor<Patient> patientCaptor = ArgumentCaptor.forClass(Patient.class);
            PatientFormDTO updatedPatientDTO = new PatientFormDTO("12345678912","William Smith","1234567891");
            underTest.updatePatient(updatedPatientDTO,prevCitizenNumber);

            // Then
            InOrder inOrder = inOrder(emfMock, emMock,repoMock, patientSpy,txMock);
            inOrder.verify(emfMock).createEntityManager();
            inOrder.verify(txMock).begin();

            inOrder.verify(patientSpy,atLeastOnce()).changePatientInfo("12345678912","William Smith","1234567891");
            inOrder.verify(repoMock).update(patientCaptor.capture(),eq(emMock));

            Patient capturedPatient = patientCaptor.getValue();
            assertThat(capturedPatient.getCitizenNumber()).isEqualTo(12345678912L);
            assertThat(capturedPatient.getFullName()).isEqualTo("William Smith");
            assertThat(capturedPatient.getPhoneNumber()).isEqualTo(1234567891L);

            inOrder.verify(txMock).commit();
            inOrder.verify(emMock).close();
        }


        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during updatePatient()")
        void update_whenUnexpected_thenThrowsServiceException() {

            doThrow(new RuntimeException()).when(repoMock).findByCitizenNumLazily(anyLong(),eq(emMock));

            try(MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {

                assertThatExceptionOfType(ServiceException.class)
                        .isThrownBy( ()->  underTest.updatePatient(defaultPatientFormDTO,1234L))
                        .withMessageContaining("Hasta güncelleme");

                jpaUtilMock.verify( ()-> JPAUtil.rollBackTransaction(txMock),times(1));
                verify(txMock).begin();
                verify(txMock,never()).commit();
                verify(emMock).close();
            }

        }


    }



    @Nested
    @DisplayName("Patient Count For Search And Total Number Tests")
    class PatientCountForSearchAndTotalNumberTests {



        @Test
        @DisplayName("Should successfully return a long value of totalPatientCount")
        void getNumberOfPatients_whenRequested_thenReturnsLongValue() {

            when(repoMock.count(eq(emMock))).thenReturn(21L);
            assertThat(underTest.getNumberOfPatients()).isEqualTo(21L);

            verify(emfMock).createEntityManager();
            verify(repoMock).count(eq(emMock));
            verify(emMock).close();
        }



        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during getNumberOfPatients()")
        void getNumberOfPatients_whenUnexpected_thenThrowsServiceException() {

            doThrow(new RuntimeException()).when(repoMock).count(eq(emMock));

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(()->underTest.getNumberOfPatients())
                    .withMessageContaining("Hasta sayısı yüklenirken");

            verify(emMock).close();
        }


        @Test
        @DisplayName("Should return expected (long) searchCount.")
        void getSearchResultCountForPagination_whenRequested_thenReturnsLongValue() {

            long searchResultCount = 12L;

            when(repoMock.countSearchResults(anyString(),anyString(),eq(emMock))).thenReturn(searchResultCount);
            assertThat(underTest.getSearchResultCountForPagination("asdf",true))
                    .isEqualTo(searchResultCount);

            verify(emfMock).createEntityManager();
            verify(emMock).close();
        }


        @Test
        @DisplayName("Should return 0 when length of a search input is less than 3")
        void getSearchResultCountForPagination_whenSearchLengthInsufficient_thenReturnsZero() {

            assertThat(underTest.getSearchResultCountForPagination("as",false))
                    .isEqualTo(0L); // search.length() is less than 3, that should return 0

        }



        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during getSearchResultCountForPagination()")
        void getSearchResultCountForPagination_whenUnexpected_thenThrowsServiceException() {

            doThrow(new RuntimeException()).when(repoMock).countSearchResults(anyString(),anyString(),eq(emMock));

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(()->underTest.getSearchResultCountForPagination("asd",false))
                    .withMessageContaining("Hasta arama sonuçları sayılırken");

            verify(emfMock).createEntityManager();
            verify(emMock).close();
        }




    }



    @Nested
    @DisplayName("Patient Search And Pagination Tests")
    class PatientSearchAndPaginationTests {


        @Test
        @DisplayName("Should successfully return a page that is list of PatientViewDTO")
        void search_whenRequestedWithValidInput_thenReturnsPage() {

            // Patient defaultPatient = new Patient("12345678912","John Doe","1234567890");
            when(repoMock.findByFieldPaginated(anyInt(),anyInt(),anyString(),anyString(),eq(emMock))).thenReturn(List.of(defaultPatient));

            List<PatientViewDTO> resultList = underTest.search(1,4,"John",true);

            verify(emfMock).createEntityManager();
            verify(repoMock).findByFieldPaginated(anyInt(),anyInt(),anyString(),anyString(),eq(emMock));


            assertThat(resultList.size()).isEqualTo(1);

            PatientViewDTO foundDTO = resultList.getFirst();
            assertThat(foundDTO.getFullName()).isEqualTo(defaultPatient.getFullName());
            assertThat(foundDTO.getCitizenNumber()).isEqualTo(defaultPatient.getCitizenNumber());
            assertThat(foundDTO.getPhoneNumber()).isEqualTo(defaultPatient.getPhoneNumber());


            verify(emMock).close();

        }



        @Test
        @DisplayName("Should throw IllegalArgumentException when pageIndex parameter is invalid")
        void search_whenPageIndexParameterInvalid_thenThrowsException() {

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.search(0,5,"name",true))
                    .withMessageContaining("Sayfa numarası");


        }



        @Test
        @DisplayName("Should throw IllegalArgumentException when pageSize parameter is invalid")
        void search_whenPageSizeParameterInvalid_thenThrowsException() {

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.search(1,-3,"name",true))
                    .withMessageContaining("Sayfa boyutu");

        }






        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during search()")
        void search_whenUnexpected_thenThrowsServiceException() {

            when(repoMock.findByFieldPaginated(anyInt(), anyInt(), anyString(), anyString(), eq(emMock)))
                    .thenThrow(new RuntimeException());

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(()->underTest.search(4,4,"qwe",false))
                    .withMessageContaining("Hasta arama sonuçları yüklenirken");

            verify(emMock).close();
        }






        @Test
        @DisplayName("Should successfully returns an integer value of patientId")
        void getPatientIdByCitizenNumber_whenExists_thenReturnsPatientId() {

            int patientId = 3;
            try {
                Field idField = Patient.class.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(defaultPatient,patientId);
            }catch (IllegalAccessException | NoSuchFieldException e){
                throw new RuntimeException();
            }

            when(repoMock.findByCitizenNumLazily(anyLong(),eq(emMock))).thenReturn(defaultPatient);

            int obtainedPatientId = underTest.getPatientIdByCitizenNumber(defaultPatient.getCitizenNumber());
            assertThat(obtainedPatientId).isEqualTo(patientId);

            verify(emfMock).createEntityManager();
            verify(repoMock).findByCitizenNumLazily(anyLong(),eq(emMock));
            verify(emMock).close();
        }


        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during getPatientIdByCitizenNumber()")
        void getPatientIdByCitizenNumber_whenUnexpected_thenThrowsServiceException() {

            doThrow(new RuntimeException()).when(repoMock).findByCitizenNumLazily(anyLong(),eq(emMock));

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(()->underTest.getPatientIdByCitizenNumber(defaultPatient.getCitizenNumber()))
                    .withMessageContaining("Hasta yüklenirken");

            verify(emMock).close();

        }



    }











}
