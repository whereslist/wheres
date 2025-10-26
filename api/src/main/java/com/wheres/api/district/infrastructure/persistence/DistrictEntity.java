package com.wheres.api.district.infrastructure.persistence;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The locality where a resource is located.
 * Features that are smaller than top-level administrative features but typically larger
 * than cities in countries that use such an additional layer in postal addressing
 * (for example, prefectures in China).
 */
@Entity
@Table(name = "districties")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class DistrictEntity {
    /**
     * The unique identifier of the district.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the district.
     */
    @Column(length = 120, nullable = false)
    @Length(min = 1, max = 120)
    @NotBlank(message = "The name of the district cannot be blank")
    private String name;
}
