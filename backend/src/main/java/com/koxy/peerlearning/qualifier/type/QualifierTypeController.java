package com.koxy.peerlearning.qualifier.type;

import com.koxy.peerlearning.qualifier.type.dto.AllQualifierTypesDTO;
import com.koxy.peerlearning.qualifier.type.dto.PostQualifierToQualifiersTypesRq;
import com.koxy.peerlearning.qualifier.type.dto.QualifierTypeDTO;
import com.koxy.peerlearning.qualifier.type.dto.QualifierTypeRq;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/qualifier-types")
public class QualifierTypeController {
    private final QualifierTypeService qualifierTypeService;

    public QualifierTypeController(QualifierTypeService qualifierTypeService) {
        this.qualifierTypeService = qualifierTypeService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<QualifierTypeDTO> getQualifierType(@PathVariable long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(qualifierTypeService.get(id));
    }

    @GetMapping
    public ResponseEntity<AllQualifierTypesDTO> getAllQualifierTypes() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(qualifierTypeService.getAll());
    }

    @PostMapping
    public ResponseEntity<QualifierTypeDTO> postQualifierType(@Valid @RequestBody QualifierTypeRq rq) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(qualifierTypeService.save(rq));
    }

    //qualifier cannot be created without qualifier type
    @PostMapping("/{typeId}/qualifiers")
    public ResponseEntity<QualifierTypeDTO> postQualifierToQualifierType(@PathVariable long typeId, @Valid @RequestBody PostQualifierToQualifiersTypesRq rq) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(qualifierTypeService.saveQualifier(typeId, rq));
    }
}
