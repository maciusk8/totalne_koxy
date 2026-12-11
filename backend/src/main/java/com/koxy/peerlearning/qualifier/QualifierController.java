package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.qualifier.dto.CreateQualifierRequest;
import com.koxy.peerlearning.qualifier.dto.QualifierDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/qualifiers")
public class QualifierController {
    private final QualifierService qualifierService;

    public QualifierController(QualifierService qualifierService) {
        this.qualifierService = qualifierService;
    }

    @GetMapping
    public List<QualifierDTO> getAll() {
        return qualifierService.getAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QualifierDTO create(@Valid @RequestBody CreateQualifierRequest request) {
        return qualifierService.create(request);
    }
}
