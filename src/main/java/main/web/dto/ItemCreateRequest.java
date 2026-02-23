package main.web.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import main.model.ItemType;
import org.hibernate.validator.constraints.URL;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ItemCreateRequest {

    //●	This page has a form for creating items, that must obey the following validation constraints:
    //○	Name (6–26 chars), XP Multiplier (1–3)
    //○	All fields required

    @NotBlank
    @Size(min = 6, max = 26)
    private String name;

    @NotNull
    private ItemType type;

    @Min(1)
    @Max(3)
    private double xpBonusMultiplier;

    @NotBlank
    @URL
    private String url;
}