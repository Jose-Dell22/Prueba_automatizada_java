package com.seleniumlab;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
// import io.github.bonigarcia.wdm.WebDriverManager; // <-- Opcional, solo para mostrar que existe

import java.time.Duration;
import java.util.Scanner;
import java.util.Set;

public class App {
    public static void main(String[] args) {

        // CONFIGURACIÓN DEL DRIVER 
        
        // Forma manual: Se debe descargar msedgedriver.exe y poner la ruta aquí
        System.setProperty("webdriver.edge.driver", "drivers/msedgedriver.exe");
        WebDriver driver = new EdgeDriver();

        // Forma automática (no activada): WebDriverManager detecta y descarga el driver correcto
        // WebDriverManager.edgedriver().setup(); // <-- Esto reemplazaría la línea de arriba

        try {
            // Ajustes iniciales
            driver.manage().window().maximize();
            driver.manage().deleteAllCookies();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));

            // Abrir Sauce Demo
            driver.get("https://www.saucedemo.com");
            System.out.println("Página de login abierta: " + driver.getCurrentUrl());

            // Espera explícita para que el campo username sea visible
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            WebElement usernameField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='user-name']"))
            );
            System.out.println("Campo username visible.");

            // Llenar el formulario de login usando XPath
            usernameField.sendKeys("standard_user");
            WebElement passwordField = driver.findElement(By.xpath("//*[@id='password']"));
            passwordField.sendKeys("secret_sauce");
            System.out.println("Usuario ingresado: " + usernameField.getAttribute("value"));
            System.out.println("Password ingresado: " + passwordField.getAttribute("value"));

            WebElement loginButton = wait.until(
                    ExpectedConditions.elementToBeClickable(By.xpath("//*[@id='login-button']"))
            );
            loginButton.click();
            System.out.println("Clic en botón login realizado.");

            // Esperar a que la página del inventario cargue
            WebElement addToCartButton = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='add-to-cart-sauce-labs-backpack']"))
            );
            System.out.println("Página de inventario cargada. Botón 'Add to cart' encontrado.");

            // Hacer clic automáticamente en "Add to cart"
            addToCartButton.click();
            System.out.println("Producto agregado al carrito.");

            // Esperar a que el carrito sea visible/clickable
            WebElement cartLink = wait.until(
                    ExpectedConditions.elementToBeClickable(By.xpath("//*[@id='shopping_cart_container']/a"))
            );

            // Hacer clic en el carrito usando JavaScript para evitar problemas de "no clickeable"
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", cartLink);

            // Esperar a que la URL cambie a la página del carrito
            wait.until(ExpectedConditions.urlContains("cart"));
            System.out.println("Se ha accedido al carrito de compras. URL actual: " + driver.getCurrentUrl());

            // Hacer clic en el botón Checkout
            WebElement checkoutButton = wait.until(
                    ExpectedConditions.elementToBeClickable(By.xpath("//*[@id='checkout']"))
            );
            checkoutButton.click();
            System.out.println("Botón 'Checkout' presionado. URL actual: " + driver.getCurrentUrl());

            // Esperar a que los campos del formulario de checkout sean visibles
            WebElement firstNameField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='first-name']"))
            );
            WebElement lastNameField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='last-name']"))
            );
            WebElement postalCodeField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id='postal-code']"))
            );

            // Enviar valores a los campos
            firstNameField.sendKeys("Juan");
            lastNameField.sendKeys("Perez");
            postalCodeField.sendKeys("12345");
            System.out.println("Datos del checkout ingresados: " +
                    firstNameField.getAttribute("value") + " " +
                    lastNameField.getAttribute("value") + " " +
                    postalCodeField.getAttribute("value"));

            // Esperar a que el botón Continue sea clickeable
            WebElement continueButton = wait.until(
                    ExpectedConditions.elementToBeClickable(By.xpath("//*[@id='continue']"))
            );

            // Hacer clic en Continue
            continueButton.click();
            System.out.println("Botón 'Continue' presionado. URL actual: " + driver.getCurrentUrl());

            // Finalizar compra
            WebElement finishButton = wait.until(
                    ExpectedConditions.elementToBeClickable(By.xpath("//*[@id='finish']"))
            );
            finishButton.click();
            System.out.println("Compra completada. URL actual: " + driver.getCurrentUrl());

            // Guardar la pestaña original
            String originalTab = driver.getWindowHandle();
            System.out.println("Pestaña original guardada.");

            // Abrir una nueva pestaña y navegar a Google
            driver.switchTo().newWindow(WindowType.TAB);
            driver.get("https://www.google.com");
            System.out.println("Nueva pestaña abierta con URL: " + driver.getCurrentUrl());

            // Esperar explícitamente hasta que haya al menos 2 pestañas abiertas
            wait.until(d -> d.getWindowHandles().size() >= 2);
            System.out.println("Número de pestañas abiertas: " + driver.getWindowHandles().size());

            // Volver a la pestaña original si existe
            Set<String> allTabs = driver.getWindowHandles();
            if (allTabs.contains(originalTab)) {
                driver.switchTo().window(originalTab);
                System.out.println("Volviendo a la pestaña original: " + driver.getCurrentUrl());
            } else {
                System.out.println("La pestaña original no está disponible.");
            }

            // Mantener navegador abierto hasta que el usuario presione Enter
            System.out.println("Navegador abierto. Presiona Ctrl+C para cerrar");
            new Scanner(System.in).nextLine();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // No cerrar el navegador automáticamente para depuración
            // driver.quit();
        }
    }
}
