package com.whereslist.api.address.entity;

import com.whereslist.api.addressLine.entity.AddressLine;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

/**
 * A simplified and redundant form of address.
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
public class Address {

    /**
     * The unique identifier of the address.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The address line, with name, district, postal code.
     */
    @ManyToOne(cascade = CascadeType.PERSIST, optional = false)
    @NotNull(message = "The address line cannot be null")
    @Valid
    private AddressLine addressLine;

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
