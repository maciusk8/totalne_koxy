package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.api.generated.api.QualifiersApi;
import com.koxy.peerlearning.api.generated.model.QualifierDto;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class QualifierController implements QualifiersApi {
    private final QualifierService qualifierService;

    public QualifierController(QualifierService qualifierService) {
        this.qualifierService = qualifierService;
    }

    @Override
    public List<QualifierDto> getAllQualifiers() {
        return qualifierService.getAll();
    }
}
