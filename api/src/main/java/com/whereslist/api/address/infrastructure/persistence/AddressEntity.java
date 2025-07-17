package com.whereslist.api.address.infrastructure.persistence;

import com.whereslist.api.addressLine.infrastructure.persistence.AddressLineEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * A simplified form of address.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "addresses")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class AddressEntity {

    /**
     * The unique identifier of the address.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The address line, with name, district, postal code.
     */
    @ManyToOne(optional = false)
    @NotNull(message = "The address line cannot be null")
    @Valid
    private AddressLineEntity addressLineEntity;

    /**
     * (Optional) The number of the address.
     */
    @Column(length = 5)
    @Length(max = 5)
    private String number;

    /**
     * (Optional) The number of the unit. For example, if it is an apartment in a building, it
     * would be the apartment number.
     */
    @Column(length = 5)
    @Length(max = 5)
    @NotBlank(message = "The number of the unit cannot be blank")
    private String unitNumber;

}
