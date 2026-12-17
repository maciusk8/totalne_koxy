package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.qualifier.dto.QualifierDTO;
import com.koxy.peerlearning.qualifier.type.QualifierType;
import com.koxy.peerlearning.qualifier.type.QualifierTypeMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QualifierServiceTest {

    @Mock
    private QualifierRepository qualifierRepository;

    @Spy
    private QualifierMapper qualifierMapper = new QualifierMapper(new QualifierTypeMapper());

    @InjectMocks
    private QualifierService qualifierService;

    @Test
    void getAll_returnsMappedDtos() {
        // given
        QualifierType type = new QualifierType("LECTURER");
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
