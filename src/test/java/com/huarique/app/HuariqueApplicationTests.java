package com.huarique.app;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "TRABAJADOR_PASSWORD=clave-prueba-trabajador",
        "ADMIN_PASSWORD=clave-prueba-admin"
})
class HuariqueApplicationTests {

    @Test
    void contextLoads() {
    }

}
