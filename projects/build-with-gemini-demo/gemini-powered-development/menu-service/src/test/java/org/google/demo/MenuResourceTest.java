package org.google.demo;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.mockito.InjectMock;
import io.restassured.http.ContentType;
import java.math.BigDecimal;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

/** Test class for MenuResource. */
@QuarkusTest
public class MenuResourceTest {

  @InjectMock MenuRepository menuRepository;

  /** Sets up the test environment before each test. */
  @BeforeEach
  public void setup() {
    Menu menu = new Menu();
    menu.id = 1L;
    menu.itemName = "Test Item";
    menu.description = "Test Description";
    menu.rating = 5;
    menu.itemPrice = BigDecimal.valueOf(10.0);
    menu.spiceLevel = 1;
    menu.tagLine = "Test Tagline";
    menu.itemImageUrl = null; // Set to null or a valid URL
    menu.itemThumbnailUrl = null; // Set to null or a valid URL
    menu.status = Status.Ready;

    Mockito.when(menuRepository.findById(1L)).thenReturn(menu);
    Mockito.when(menuRepository.listAll()).thenReturn(Collections.singletonList(menu));
    Mockito.doAnswer(
            invocation -> {
              Menu m = invocation.getArgument(0);
              m.id = 1L;
              return null;
            })
        .when(menuRepository)
        .persist(any(Menu.class));
  }

  /** Tests the creation of a menu item. */
  @Test
  public void testCreateMenu() {
    Menu menu = new Menu();
    menu.itemName = "Test Item";
    menu.description = "Test Description";
    menu.rating = 5;
    menu.itemPrice = java.math.BigDecimal.valueOf(10.0);
    menu.spiceLevel = 1;
    menu.tagLine = "Test Tagline";
    menu.itemImageUrl = null; // Set to null or a valid URL
    menu.itemThumbnailUrl = null; // Set to null or a valid URL
    menu.status = Status.Ready;

    given()
        .contentType(ContentType.JSON)
        .body(menu)
        .when()
        .post("/menu")
        .then()
        .statusCode(200)
        .body("id", notNullValue())
        .body("itemName", is("Test Item"));
  }

  /** Tests the update of a menu item. */
  @Test
  public void testUpdateMenu() {
    Menu menu = new Menu();
    menu.itemName = "Updated Item";
    menu.description = "Updated Description";
    menu.rating = 4;

    given()
        .contentType(ContentType.JSON)
        .body(menu)
        .when()
        .put("/menu/1")
        .then()
        .statusCode(200)
        .body("itemName", is("Updated Item"))
        .body("description", is("Updated Description"))
        .body("rating", is(4));
  }

  /** Tests the validation of the rating field. */
  @Test
  public void testRatingValidation() {
    Menu menu = new Menu();
    menu.itemName = "Test Item";
    menu.description = "Test Description";
    menu.rating = 0; // Invalid rating
    menu.itemPrice = java.math.BigDecimal.valueOf(10.0);
    menu.spiceLevel = 1;
    menu.tagLine = "Test Tagline";
    menu.itemImageUrl = null; // Set to null or a valid URL
    menu.itemThumbnailUrl = null; // Set to null or a valid URL
    menu.status = Status.Ready;

    given()
        .contentType(ContentType.JSON)
        .body(menu)
        .when()
        .post("/menu")
        .then()
        .statusCode(400); // Bad Request
  }
}
