package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.qualifier.dto.CreateQualifierRequest;
import com.koxy.peerlearning.qualifier.dto.QualifierDTO;
import com.koxy.peerlearning.qualifier.type.QualifierType;
import com.koxy.peerlearning.qualifier.type.QualifierTypeRepository;
import com.koxy.peerlearning.qualifier.type.dto.QualifierTypeDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QualifierServiceTest {

    @Mock
    private QualifierRepository qualifierRepository;

    @Mock
    private QualifierTypeRepository qualifierTypeRepository;

    @InjectMocks
    private QualifierService qualifierService;

    @Test
    void getAll_returnsMappedDtos() {
        // given
        QualifierType type = mock(QualifierType.class);
        when(type.toDTO()).thenReturn(new QualifierTypeDTO(2L, "LECTURER", List.of()));
        Qualifier qualifier = new Qualifier("Adam Kowalczyk", type);
        when(qualifierRepository.findAll()).thenReturn(List.of(qualifier));

        // when
        List<QualifierDTO> result = qualifierService.getAll();

        // then
        assertEquals(1, result.size());
        assertEquals("Adam Kowalczyk", result.get(0).getName());
        assertEquals("LECTURER", result.get(0).getType().name());
    }
}
