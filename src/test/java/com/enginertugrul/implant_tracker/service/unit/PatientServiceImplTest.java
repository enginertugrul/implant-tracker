package com.enginertugrul.implant_tracker.service.unit;

import com.enginertugrul.implant_tracker.transaction.TransactionRunner;
import com.enginertugrul.implant_tracker.transaction.TransactionalOperation;
import com.enginertugrul.implant_tracker.exception.DuplicatePatientException;
import com.enginertugrul.implant_tracker.exception.ServiceException;
import com.enginertugrul.implant_tracker.model.dto.patient.PatientFormDTO;
import com.enginertugrul.implant_tracker.model.dto.patient.PatientViewDTO;
import com.enginertugrul.implant_tracker.model.entity.Patient;
import com.enginertugrul.implant_tracker.repository.patient.IPatientRepository;
import com.enginertugrul.implant_tracker.service.patient.PatientServiceImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.sql.SQLException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceImplTest {


    @Mock
    private EntityManager emMock;

    @Mock
    private IPatientRepository repoMock;

    @Mock
    TransactionRunner txRunnerMock;

    @InjectMocks
    private PatientServiceImpl underTest;

    private final PatientFormDTO defaultPatientFormDTO = new PatientFormDTO("12345678912","John Doe","1234567890");
    private final Patient defaultPatient = new Patient("12345678912","John Doe","1234567890");


    @BeforeEach
    void setUp() {
        lenient().when(txRunnerMock.executeInTransaction(any())).thenAnswer(invocation ->{
            TransactionalOperation<?> operation = invocation.getArgument(0);
            return operation.execute(emMock);
        });
        lenient().when(txRunnerMock.executeReadOnly(any())).thenAnswer(invocation -> {
            TransactionalOperation<?> operation = invocation.getArgument(0);
            return operation.execute(emMock);
        });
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

            verify(txRunnerMock).executeInTransaction(any());
            verify(repoMock).save(patientCaptor.capture(),eq(emMock));
            verify(emMock).flush();


            Patient capturedPatient = patientCaptor.getValue();

            assertThat(capturedPatient.getFullName()).isEqualTo(defaultPatientFormDTO.getFullName());
            assertThat(capturedPatient.getCitizenNumber()).isEqualTo(Long.parseLong(defaultPatientFormDTO.getCitizenNumber()));
            assertThat(capturedPatient.getPhoneNumber()).isEqualTo(Long.parseLong(defaultPatientFormDTO.getPhoneNumber()));

        }


        @Test
        @DisplayName("Should throw DuplicatePatientException when unique citizen number already exists")
        void create_whenCitizenNumberExists_thenThrowsDuplicateException() {

            // Given
            Long existingCitizenNumber = defaultPatient.getCitizenNumber();


            // When

            doThrow(new ConstraintViolationException("dup,",new SQLException(),"constraint"))
                    .when(repoMock).save(argThat(patient -> patient.getCitizenNumber().equals(existingCitizenNumber)), eq(emMock));


            // Then
            assertThatExceptionOfType(DuplicatePatientException.class)
                    .isThrownBy(() -> underTest.createPatient(defaultPatientFormDTO))
                    .withMessageContaining("TC kimlik numarası: `");


        }


        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during createPatient()")
        void create_whenUnexpected_thenThrowsServiceException() {

            doThrow(new RuntimeException()).when(repoMock).save(any(Patient.class), eq(emMock));

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(() -> underTest.createPatient(defaultPatientFormDTO))
                    .withMessageContaining("Hasta kaydedilirken");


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

            verify(txRunnerMock).executeInTransaction(any());
            verify(repoMock).delete(eq(defaultPatient),eq(emMock));
        }


        @Test
        @DisplayName("Should throw IllegalArgumentException when no such Patient exists")
        void delete_whenNoSuchPatient_thenThrowsIllegalArgumentException() {
            Long nonExistingCitizenNumber = 99999999999L;
            when(repoMock.findByCitizenNumLazily(eq(nonExistingCitizenNumber), eq(emMock)))
                    .thenThrow(new NoResultException());

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> underTest.deletePatient(nonExistingCitizenNumber))
                    .withMessageContaining("kimlik numarasına sahip hasta, mevcut olmadığı için silinemez");
        }


        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during deletePatient()")
        void delete_whenUnexpected_thenThrowsServiceException() {

            // Given
            Long targetCitizenNumber = defaultPatient.getCitizenNumber();
            when(repoMock.findByCitizenNumLazily(eq(targetCitizenNumber), eq(emMock))).thenReturn(defaultPatient);

            // When
            doThrow(new RuntimeException()).when(repoMock).delete(eq(defaultPatient), eq(emMock));

            // Then
            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(() -> underTest.deletePatient(Long.parseLong(defaultPatientFormDTO.getCitizenNumber())))
                    .withMessageContaining("Hasta silinirken");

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
            InOrder inOrder = inOrder(txRunnerMock, repoMock, patientSpy);
            inOrder.verify(txRunnerMock).executeInTransaction(any());

            inOrder.verify(patientSpy,times(1)).modifyPatientFields("12345678912","William Smith","1234567891");
            inOrder.verify(repoMock).update(patientCaptor.capture(),eq(emMock));

            Patient capturedPatient = patientCaptor.getValue();
            assertThat(capturedPatient.getCitizenNumber()).isEqualTo(12345678912L);
            assertThat(capturedPatient.getFullName()).isEqualTo("William Smith");
            assertThat(capturedPatient.getPhoneNumber()).isEqualTo(1234567891L);

        }


        @Test
        @DisplayName("Should throw DuplicatePatientException when unique citizen number already exists on updatePatient()")
        void update_whenCitizenNumberExists_thenThrowsDuplicateException() {

            // Given
            Patient existingPatient = defaultPatient;
            long prevCitizenNumber = existingPatient.getCitizenNumber();
            when(repoMock.findByCitizenNumLazily(eq(prevCitizenNumber),eq(emMock))).thenReturn(existingPatient);

            // When
            doThrow(new ConstraintViolationException("dup",new SQLException(),"constraint"))
                    .when(repoMock).update(any(Patient.class), eq(emMock));

            // Then
            assertThatExceptionOfType(DuplicatePatientException.class)
                    .isThrownBy( ()-> underTest.updatePatient(defaultPatientFormDTO,prevCitizenNumber))
                    .withMessageContaining("TC kimlik numarası: `");


        }


        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during updatePatient()")
        void update_whenUnexpected_thenThrowsServiceException() {

            Long prevCitizenNumber = 1234L;

            doThrow(new RuntimeException()).when(repoMock).findByCitizenNumLazily(eq(prevCitizenNumber), eq(emMock));

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(() -> underTest.updatePatient(defaultPatientFormDTO, prevCitizenNumber))
                    .withMessageContaining("Hasta güncelleme");

        }


    }



    @Nested
    @DisplayName("Patient Count For Search And Total Number Tests")
    class PatientCountForSearchAndTotalNumberTests {



        @Test
        @DisplayName("Should successfully return a long value of totalPatientCount")
        void getNumberOfPatients_whenRequested_thenReturnsLongValue() {

            // Given
            Long actualPatientCount = 21L;
            when(repoMock.count(eq(emMock))).thenReturn(actualPatientCount);

            // When
            Long expectedPatientCount = underTest.getNumberOfPatients();

            // Then
            verify(txRunnerMock).executeReadOnly(any());
            assertThat(actualPatientCount).isEqualTo(expectedPatientCount);

        }



        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during getNumberOfPatients()")
        void getNumberOfPatients_whenUnexpected_thenThrowsServiceException() {

            doThrow(new RuntimeException()).when(repoMock).count(eq(emMock));

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(()->underTest.getNumberOfPatients())
                    .withMessageContaining("Hasta sayısı yüklenirken");

        }


        @Test
        @DisplayName("Should return expected (long) searchCount.")
        void getSearchResultCountForPagination_whenRequested_thenReturnsLongValue() {

            // Given
            long searchResultCount = 12L;
            when(repoMock.countSearchResults(anyString(),anyString(),eq(emMock))).thenReturn(searchResultCount);

            // When
            long expectedResultCount = underTest.getSearchResultCountForPagination("asdf",true);

            // Then
            assertThat(searchResultCount).isEqualTo(expectedResultCount);
            verify(txRunnerMock).executeReadOnly(any());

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

            verify(txRunnerMock).executeReadOnly(any());
            verify(repoMock).findByFieldPaginated(anyInt(),anyInt(),anyString(),anyString(),eq(emMock));


            assertThat(resultList.size()).isEqualTo(1);

            PatientViewDTO foundDTO = resultList.getFirst();
            assertThat(foundDTO.getFullName()).isEqualTo(defaultPatient.getFullName());
            assertThat(foundDTO.getCitizenNumber()).isEqualTo(defaultPatient.getCitizenNumber());
            assertThat(foundDTO.getPhoneNumber()).isEqualTo(defaultPatient.getPhoneNumber());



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

            verify(txRunnerMock).executeReadOnly(any());
            verify(repoMock).findByCitizenNumLazily(eq(defaultPatient.getCitizenNumber()),eq(emMock));
        }


        @Test
        @DisplayName("Should throw IllegalArgumentException when patient couldn't be found")
        void getPatientIdByCitizenNumber_whenPatientNotFound_thenThrowsException() {

            long nonExistentCitizenNumber = 99999999999L;

            doThrow( new NoResultException()).when(repoMock).findByCitizenNumLazily(nonExistentCitizenNumber,emMock);

            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy( () ->  underTest.getPatientIdByCitizenNumber(nonExistentCitizenNumber));

        }


        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during getPatientIdByCitizenNumber()")
        void getPatientIdByCitizenNumber_whenUnexpected_thenThrowsServiceException() {

            doThrow(new RuntimeException()).when(repoMock).findByCitizenNumLazily(anyLong(),eq(emMock));

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy(()->underTest.getPatientIdByCitizenNumber(defaultPatient.getCitizenNumber()))
                    .withMessageContaining("Hasta yüklenirken");


        }



    }











}
