package com.whereslist.api.addressLine.infrastructure.persistence;

import com.whereslist.api.district.infrastructure.persistence.DistrictEntity;
import com.whereslist.api.postalCode.infrastructure.persistence.PostalCodeEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The line of an address, with the type, name and number.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "address_lines")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class AddressLineEntity {

    /**
     * The unique identifier of the address line.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the address, e.g., 4th, de mayo.
     */
    @Column(length = 60, nullable = false)
    @Length(min = 1, max = 60)
    @NotBlank(message = "The name of the address cannot be blank")
    private String name;

    /**
     * The district of the address.
     */
    @ManyToOne(optional = false)
    @NotNull(message = "The district cannot be null")
    @Valid
    private DistrictEntity districtEntity;

    /**
     * (Optional) The postal code.
     */
    @OneToOne
    @Valid
    private PostalCodeEntity postalCodeEntity;

    /**
     * Indicates whether the address line is revised or not. False by default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean revised = false;
}
