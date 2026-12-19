package com.franchise.api.service.support;

import static com.franchise.api.support.TestData.branch;
import static com.franchise.api.support.TestData.franchise;
import static com.franchise.api.support.TestData.product;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.franchise.api.exception.DuplicateResourceException;
import com.franchise.api.exception.ResourceNotFoundException;
import com.franchise.api.model.Branch;
import com.franchise.api.model.Franchise;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FranchiseRulesTest {

    @Test
    @DisplayName("findBranch devuelve la sucursal por id")
    void findBranchReturnsBranch() {
        Franchise franchise = franchise("f-1", "Burger", branch("b-1", "Centro"), branch("b-2", "Norte"));

        assertThat(FranchiseRules.findBranch(franchise, "b-2").getName()).isEqualTo("Norte");
    }

    @Test
    @DisplayName("findBranch lanza 404 si la sucursal no existe")
    void findBranchThrowsWhenMissing() {
        Franchise franchise = franchise("f-1", "Burger", branch("b-1", "Centro"));

        assertThatThrownBy(() -> FranchiseRules.findBranch(franchise, "b-9"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("b-9");
    }

    @Test
    @DisplayName("findProduct lanza 404 si el producto no existe")
    void findProductThrowsWhenMissing() {
        Branch branch = branch("b-1", "Centro", product("p-1", "Papas", 10));

        assertThatThrownBy(() -> FranchiseRules.findProduct(branch, "p-9"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Nombre de sucursal repetido sin importar mayúsculas → 409")
    void duplicateBranchNameIgnoringCase() {
        Franchise franchise = franchise("f-1", "Burger", branch("b-1", "Centro"));

        assertThatThrownBy(() -> FranchiseRules.ensureUniqueBranchName(franchise, "CENTRO", null))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    @DisplayName("Renombrar una sucursal con su propio nombre está permitido")
    void sameBranchCanKeepItsName() {
        Franchise franchise = franchise("f-1", "Burger", branch("b-1", "Centro"));

        assertThatCode(() -> FranchiseRules.ensureUniqueBranchName(franchise, "centro", "b-1"))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Nombre de producto repetido en la misma sucursal → 409")
    void duplicateProductName() {
        Branch branch = branch("b-1", "Centro", product("p-1", "Papas", 10));

        assertThatThrownBy(() -> FranchiseRules.ensureUniqueProductName(branch, " papas ".trim(), null))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    @DisplayName("Listas nulas se inicializan vacías")
    void nullListsAreInitialized() {
        Franchise franchise = Franchise.builder().id("f-1").name("Burger").branches(null).build();
        Branch branch = Branch.builder().id("b-1").name("Centro").products(null).build();

        assertThat(FranchiseRules.branches(franchise)).isEmpty();
        assertThat(FranchiseRules.products(branch)).isEmpty();
    }
}
