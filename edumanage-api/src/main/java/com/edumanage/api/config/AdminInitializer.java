
package com.edumanage.api.config;

import com.edumanage.api.model.*;
import com.edumanage.api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class AdminInitializer {

 @Bean
 CommandLineRunner crearAdmin(
         UsuarioRepository repo,
         PasswordEncoder encoder,
         @Value("${app.admin.username:}") String username,
         @Value("${app.admin.email:}") String email,
         @Value("${app.admin.password:}") String password) {

  return args -> {

   if (username.isBlank() || email.isBlank() || password.isBlank()) {
    System.out.println("Datos del administrador incompletos.");
    return;
   }

   if (repo.existsByUsername(username)) {
    System.out.println("El administrador ya existe.");
    return;
   }

   if (repo.existsByEmail(email)) {
    System.out.println("El correo ya está registrado.");
    return;
   }

   Usuario u = new Usuario();
   u.setUsername(username);
   u.setEmail(email);
   u.setPassword(encoder.encode(password));
   u.setRoles(Set.of(Rol.ROLE_ADMIN));
   u.setActivo(true);

   repo.save(u);

   System.out.println("Administrador inicial creado correctamente.");
  };
 }
}
