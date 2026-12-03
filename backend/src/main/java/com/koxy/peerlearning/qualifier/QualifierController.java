package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.qualifier.dto.CreateQualifierRequest;
import com.koxy.peerlearning.qualifier.dto.QualifierDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public List<QualifierDTO> getAllQualifiers() {
        return this.qualifierService.findAll().stream().map(Qualifier::toDTO).toList();
    }

    @PostMapping
    public ResponseEntity<QualifierDTO> createQualifier(@RequestBody CreateQualifierRequest request) {
        Qualifier created = this.qualifierService.createOrGet(request.name(), request.type());
        return ResponseEntity.status(HttpStatus.CREATED).body(created.toDTO());
    }
}
