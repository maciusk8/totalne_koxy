package com.koxy.peerlearning.user;

import com.koxy.peerlearning.api.generated.model.AppUserDto;
import org.springframework.stereotype.Component;

@Component
public class AppUserMapper {

    public AppUserDto toDTO(AppUser user) {
        return new AppUserDto(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEdition() == null ? null : user.getEdition().getId(),
                user.getEdition() == null ? null : user.getEdition().getName(),
                user.getCurrentSemester() == null ? null : user.getCurrentSemester().getId(),
                user.getCurrentSemester() == null ? null : user.getCurrentSemester().getName()
        );
    }
}
