package com.koxy.peerlearning.qualifier.type;

import com.koxy.peerlearning.api.generated.api.QualifierTypesApi;
import com.koxy.peerlearning.api.generated.model.AllQualifierTypesDto;
import com.koxy.peerlearning.api.generated.model.CreateQualifierForTypeRequest;
import com.koxy.peerlearning.api.generated.model.CreateQualifierTypeRequest;
import com.koxy.peerlearning.api.generated.model.QualifierTypeDto;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class QualifierTypeController implements QualifierTypesApi {
    private final QualifierTypeService qualifierTypeService;

    public QualifierTypeController(QualifierTypeService qualifierTypeService) {
        this.qualifierTypeService = qualifierTypeService;
    }

    @Override
    public QualifierTypeDto getQualifierType(Integer id) {
        return qualifierTypeService.get(id);
    }

    @Override
    public AllQualifierTypesDto getAllQualifierTypes() {
        return qualifierTypeService.getAll();
    }

    @Override
    public QualifierTypeDto createQualifierType(CreateQualifierTypeRequest body) {
        return qualifierTypeService.save(body);
    }

    //qualifier cannot be created without qualifier type
    @Override
    public QualifierTypeDto addQualifierToType(Integer typeId, CreateQualifierForTypeRequest body) {
        return qualifierTypeService.saveQualifier(typeId, body);
    }
}
