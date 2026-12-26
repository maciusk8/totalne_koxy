package com.koxy.peerlearning.qualifier.type;

import com.koxy.peerlearning.api.generated.model.AllQualifierTypesDto;
import com.koxy.peerlearning.api.generated.model.CreateQualifierForTypeRequest;
import com.koxy.peerlearning.api.generated.model.CreateQualifierTypeRequest;
import com.koxy.peerlearning.api.generated.model.QualifierItemDto;
import com.koxy.peerlearning.api.generated.model.QualifierTypeDto;
import com.koxy.peerlearning.exception.EntityAlreadyExistsException;
import com.koxy.peerlearning.qualifier.Qualifier;
import com.koxy.peerlearning.qualifier.QualifierRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class QualifierTypeServiceTest {

    @Mock
    private QualifierTypeRepository qualifierTypeRepository;

    @Mock
    private QualifierRepository qualifierRepository;

    @Spy
    private QualifierTypeMapper qualifierTypeMapper = new QualifierTypeMapper();

    @InjectMocks
    private QualifierTypeService qualifierTypeService;

    @Test
    void save_savesTrimmedQualifierTypeAndReturnsDto() {
        // given
        CreateQualifierTypeRequest request = new CreateQualifierTypeRequest("  SUBJECT  ");
        given(qualifierTypeRepository.existsByNameIgnoreCase("SUBJECT")).willReturn(false);
        given(qualifierTypeRepository.save(any(QualifierType.class)))
                .willAnswer(inv -> withId(inv.<QualifierType>getArgument(0), 1L));

        // when
        QualifierTypeDto result = qualifierTypeService.save(request);

        // then
        ArgumentCaptor<QualifierType> captor = ArgumentCaptor.forClass(QualifierType.class);
        then(qualifierTypeRepository).should().save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("SUBJECT");

        assertThat(result)
                .returns(1L, QualifierTypeDto::id)
                .returns("SUBJECT", QualifierTypeDto::name);
        assertThat(result.qualifiers()).isEmpty();
    }

    @Test
    void save_throwsConflictWhenQualifierTypeAlreadyExists() {
        // given
        given(qualifierTypeRepository.existsByNameIgnoreCase("SUBJECT")).willReturn(true);

        // when & then
        assertThatExceptionOfType(EntityAlreadyExistsException.class)
                .isThrownBy(() -> qualifierTypeService.save(new CreateQualifierTypeRequest("SUBJECT")))
                .withMessage("QualifierType already exists");

        then(qualifierTypeRepository).should(never()).save(any());
    }

    @Test
    void get_returnsQualifierTypeWithQualifiersWhenFound() {
        // given
        QualifierType subject = qualifierType(1L, "SUBJECT");
        subject.addQualifier(qualifier(10L, "Technologie Obiektowe", subject));
        subject.addQualifier(qualifier(11L, "Bazy danych", subject));
        given(qualifierTypeRepository.findById(1L)).willReturn(Optional.of(subject));

        // when
        QualifierTypeDto result = qualifierTypeService.get(1L);

        // then
        assertThat(result)
                .returns(1L, QualifierTypeDto::id)
                .returns("SUBJECT", QualifierTypeDto::name);
        assertThat(result.qualifiers())
                .extracting(QualifierItemDto::id, QualifierItemDto::name)
                .containsExactly(
                        tuple(10L, "Technologie Obiektowe"),
                        tuple(11L, "Bazy danych")
                );
    }

    @Test
    void get_throwsNotFoundWhenQualifierTypeDoesNotExist() {
        // given
        given(qualifierTypeRepository.findById(99L)).willReturn(Optional.empty());

        // when & then
        assertThatExceptionOfType(EntityNotFoundException.class)
                .isThrownBy(() -> qualifierTypeService.get(99L))
                .withMessage("QualifierType not found");
    }

    @Test
    void getAll_returnsAllQualifierTypesWithTheirQualifiers() {
        // given
        QualifierType subject = qualifierType(1L, "SUBJECT");
        subject.addQualifier(qualifier(10L, "Technologie Obiektowe", subject));
        QualifierType edition = qualifierType(2L, "EDITION");
        given(qualifierTypeRepository.findAll()).willReturn(List.of(subject, edition));

        // when
        AllQualifierTypesDto result = qualifierTypeService.getAll();

        // then
        assertThat(result.types())
                .extracting(QualifierTypeDto::id, QualifierTypeDto::name)
                .containsExactly(
                        tuple(1L, "SUBJECT"),
                        tuple(2L, "EDITION")
                );
        assertThat(result.types().getFirst().qualifiers())
                .extracting(QualifierItemDto::id, QualifierItemDto::name)
                .containsExactly(tuple(10L, "Technologie Obiektowe"));
        assertThat(result.types().get(1).qualifiers()).isEmpty();
    }

    @Test
    void getAll_returnsEmptyListWhenNoQualifierTypesExist() {
        // given
        given(qualifierTypeRepository.findAll()).willReturn(List.of());

        // when
        AllQualifierTypesDto result = qualifierTypeService.getAll();

        // then
        assertThat(result.types()).isEmpty();
    }

    @Test
    void saveQualifier_savesTrimmedQualifierAttachesToTypeAndReturnsUpdatedDto() {
        // given
        QualifierType subject = qualifierType(1L, "SUBJECT");
        subject.addQualifier(qualifier(10L, "Technologie Obiektowe", subject));

        given(qualifierTypeRepository.findById(1L)).willReturn(Optional.of(subject));
        given(qualifierRepository.existsByNameIgnoreCaseAndType("Sieci komputerowe", subject))
                .willReturn(false);
        given(qualifierRepository.save(any(Qualifier.class)))
                .willAnswer(inv -> withId(inv.<Qualifier>getArgument(0), 11L));

        // when
        QualifierTypeDto result = qualifierTypeService.saveQualifier(
                1L,
                new CreateQualifierForTypeRequest("  Sieci komputerowe  ")
        );

        // then
        ArgumentCaptor<Qualifier> captor = ArgumentCaptor.forClass(Qualifier.class);
        then(qualifierRepository).should().save(captor.capture());
        assertThat(captor.getValue())
                .returns("Sieci komputerowe", Qualifier::getName)
                .returns(subject, Qualifier::getType);

        assertThat(result.qualifiers())
                .extracting(QualifierItemDto::id, QualifierItemDto::name)
                .containsExactly(
                        tuple(10L, "Technologie Obiektowe"),
                        tuple(11L, "Sieci komputerowe")
                );
    }

    @Test
    void saveQualifier_throwsNotFoundWhenQualifierTypeDoesNotExist() {
        // given
        given(qualifierTypeRepository.findById(99L)).willReturn(Optional.empty());

        // when & then
        assertThatExceptionOfType(EntityNotFoundException.class)
                .isThrownBy(() -> qualifierTypeService.saveQualifier(
                        99L,
                        new CreateQualifierForTypeRequest("Technologie Obiektowe")
                ))
                .withMessage("QualifierType not found");

        then(qualifierRepository).shouldHaveNoInteractions();
    }

    @Test
    void saveQualifier_throwsConflictWhenQualifierAlreadyExistsForType() {
        // given
        QualifierType subject = qualifierType(1L, "SUBJECT");
        given(qualifierTypeRepository.findById(1L)).willReturn(Optional.of(subject));
        given(qualifierRepository.existsByNameIgnoreCaseAndType("Technologie Obiektowe", subject))
                .willReturn(true);

        // when & then
        assertThatExceptionOfType(EntityAlreadyExistsException.class)
                .isThrownBy(() -> qualifierTypeService.saveQualifier(
                        1L,
                        new CreateQualifierForTypeRequest("Technologie Obiektowe")
                ))
                .withMessage("Qualifier already exists for this type");

        then(qualifierRepository).should(never()).save(any());
    }

    private static QualifierType qualifierType(long id, String name) {
        return withId(new QualifierType(name), id);
    }

    private static Qualifier qualifier(long id, String name, QualifierType type) {
        return withId(new Qualifier(name, type), id);
    }

    private static <T> T withId(T entity, long id) {
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }
}
