package com.voyra.common.page;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageQueryTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void defaultValuesShouldBeAppliedWhenInputsAreNull() {
        PageQuery query = new PageQuery(null, null);

        assertEquals(1, query.pageNum());
        assertEquals(10, query.pageSize());
        assertTrue(validator.validate(query).isEmpty());
    }

    @Test
    void noArgConstructorShouldUseDefaultValues() {
        PageQuery query = new PageQuery();

        assertEquals(1, query.pageNum());
        assertEquals(10, query.pageSize());
        assertTrue(validator.validate(query).isEmpty());
    }

    @Test
    void explicitValidValuesShouldBePreserved() {
        PageQuery query = new PageQuery(3, 25);

        assertEquals(3, query.pageNum());
        assertEquals(25, query.pageSize());
        assertTrue(validator.validate(query).isEmpty());
    }

    @Test
    void boundaryValuesShouldPassValidation() {
        assertTrue(validator.validate(new PageQuery(1, 1)).isEmpty());
        assertTrue(validator.validate(new PageQuery(1, 100)).isEmpty());
    }

    @Test
    void pageNumBelowOneShouldNotBeNormalizedAndShouldViolateConstraint() {
        PageQuery query = new PageQuery(0, 10);

        assertEquals(0, query.pageNum());
        assertViolationOnProperty(query, "pageNum");
    }

    @Test
    void negativePageNumShouldViolateConstraint() {
        PageQuery query = new PageQuery(-1, 10);

        assertViolationOnProperty(query, "pageNum");
    }

    @Test
    void pageSizeBelowOneShouldViolateConstraint() {
        PageQuery query = new PageQuery(1, 0);

        assertEquals(0, query.pageSize());
        assertViolationOnProperty(query, "pageSize");
    }

    @Test
    void pageSizeAboveMaximumShouldViolateConstraint() {
        PageQuery query = new PageQuery(1, 101);

        assertViolationOnProperty(query, "pageSize");
    }

    private void assertViolationOnProperty(PageQuery query, String property) {
        Set<ConstraintViolation<PageQuery>> violations = validator.validate(query);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals(property)));
    }
}
