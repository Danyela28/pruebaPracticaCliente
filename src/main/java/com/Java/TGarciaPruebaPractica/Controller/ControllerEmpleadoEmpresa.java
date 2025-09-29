
package com.Java.TGarciaPruebaPractica.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("empleado")
public class ControllerEmpleadoEmpresa {
    
    @GetMapping
    public String Index(Model model) {

            RestTemplate restTemplate = new RestTemplate();

        ResponseEntity<Result<List<Usuario>>> responseEntity = restTemplate.exchange("http://localhost:8081/api/usuario",
                HttpMethod.GET,
                HttpEntity.EMPTY,
                new ParameterizedTypeReference<Result<List<Usuario>>>() {
        });

        if (responseEntity.getStatusCode() == HttpStatusCode.valueOf(200)) {
            model.addAttribute("usuarioBusqueda", new Usuario());

            Result result = responseEntity.getBody();

            System.out.print(responseEntity.getBody());

            if (result.correct) {
                model.addAttribute("usuarios", result.object);
            } else {
                model.addAttribute("usuarios", null);
            }
        }

        return "UsuarioIndex";
    }

//    @PostMapping
//    public String Index(Model model, @ModelAttribute("usuarioBusqueda")Usuario usuarioBusqueda){
//        
//        Result result = usuarioDAOImplementation.UsuarioDireccionGetAll(usuarioBusqueda);
//        
//        model.addAttribute("usuarios", result.objects);
//        model.addAttribute("roles", rolDAOImplementation.GetAll().objects);
//        
//        return "UsuarioIndex";
//    }

    @GetMapping("/action/{IdUsuario}")
    public String add(Model model, @PathVariable("IdUsuario") int IdUsuario) {

        
        if (IdUsuario == 0) {
            RestTemplate restTemplate = new RestTemplate();

            ResponseEntity<Result<List<Rol>>> responseRoles = restTemplate.exchange("http://localhost:8081/api/Rol",
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    new ParameterizedTypeReference<Result<List<Rol>>>() {
            });

            ResponseEntity<Result<List<Pais>>> responsePaises = restTemplate.exchange("http://localhost:8081/api/pais",
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    new ParameterizedTypeReference<Result<List<Pais>>>() {
            });

            if (responseRoles.getStatusCode() == HttpStatusCode.valueOf(200)) {
                Result<List<Rol>> resultRoles = responseRoles.getBody();
                if (resultRoles != null && resultRoles.correct) {
                    model.addAttribute("roles", resultRoles.object);
                }
            }
            if (responsePaises.getStatusCode() == HttpStatusCode.valueOf(200)) {
                Result<List<Pais>> resultPaises = responsePaises.getBody();
                if (resultPaises != null && resultPaises.correct) {
                    model.addAttribute("paises", resultPaises.object);
                }
            }

            Usuario usuario = new Usuario();
            
            
            model.addAttribute("usuario", usuario);

            return "UsuarioForm";
        } else {

            RestTemplate restTemplate = new RestTemplate();

            ResponseEntity<Result<Usuario>> responseUsuario = restTemplate.exchange("http://localhost:8081/api/usuario/" + IdUsuario,
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    new ParameterizedTypeReference<Result<Usuario>>() {
            });
            ResponseEntity<Result<List<Rol>>> responseRoles = restTemplate.exchange("http://localhost:8081/api/Rol",
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    new ParameterizedTypeReference<Result<List<Rol>>>() {
            });

            ResponseEntity<Result<List<Pais>>> responsePaises = restTemplate.exchange("http://localhost:8081/api/pais",
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    new ParameterizedTypeReference<Result<List<Pais>>>() {
            });

            if (responseUsuario.getStatusCode() == HttpStatusCode.valueOf(200)) {
                Result<Usuario> resultUsuario = responseUsuario.getBody();
                if (resultUsuario != null && resultUsuario.correct) {
                    model.addAttribute("usuario", resultUsuario.object);
                }
            }

            if (responseRoles.getStatusCode() == HttpStatusCode.valueOf(200)) {
                Result<List<Rol>> resultRoles = responseRoles.getBody();
                if (resultRoles != null && resultRoles.correct) {
                    model.addAttribute("roles", resultRoles.object);
                }
            }
            if (responsePaises.getStatusCode() == HttpStatusCode.valueOf(200)) {
                Result<List<Pais>> resultPaises = responsePaises.getBody();
                if (resultPaises != null && resultPaises.correct) {
                    model.addAttribute("paises", resultPaises.object);
                }
            }

            return "UsuarioDetail";
        }
    }

    @GetMapping("formEditable")
    public String formEditable(
            @RequestParam int IdUsuario,
            @RequestParam(required = false) Integer IdDireccion,
            Model model) {

         RestTemplate restTemplate = new RestTemplate();
///---Editar Usuario------------
if (IdDireccion == null || IdDireccion == -1) {
    try {
        ResponseEntity<Result<Usuario>> responseUsuario = restTemplate.exchange(
            "http://localhost:8081/api/usuario/" + IdUsuario,
            HttpMethod.GET,
            HttpEntity.EMPTY,
            new ParameterizedTypeReference<Result<Usuario>>() {}
        );

        if (responseUsuario.getStatusCode() == HttpStatus.OK) {
            Result<Usuario> resultUsuario = responseUsuario.getBody();
            if (resultUsuario != null && resultUsuario.correct) {
                Usuario usuario = resultUsuario.object;
                
                // REEMPLAZAR todas las direcciones con una que tenga ID = -1
                usuario.setDirecciones(new ArrayList<>());
                Direccion direccionUsuario = new Direccion();
                direccionUsuario.setIdDireccion(-1);
                usuario.getDirecciones().add(direccionUsuario);
                
                model.addAttribute("usuario", usuario);
            }
        }
    } catch (Exception e) {
        // Manejar error
        model.addAttribute("error", "Error al obtener usuario: " + e.getMessage());
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(IdUsuario);
        
        // Crear lista con una dirección que tenga ID -1
        usuario.setDirecciones(new ArrayList<>());
        Direccion direccionVacia = new Direccion();
        direccionVacia.setIdDireccion(-1);
        usuario.getDirecciones().add(direccionVacia);
        
        model.addAttribute("usuario", usuario);
    }

    // Cargar datos adicionales
    cargarDatosAdicionales(model, null, restTemplate);


    //-----------Agregar Dirección---------------------
    } else if (IdDireccion == 0) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(IdUsuario);
        usuario.setDirecciones(new ArrayList<>());
        usuario.getDirecciones().add(new Direccion(0));
        model.addAttribute("usuario", usuario);

        // Llamar al método auxiliar pasando null como dirección
        cargarDatosAdicionales(model, null, restTemplate);
    


    //-----------Editar Dirección---------------------      
    } else {
        try {
            ResponseEntity<Result<Direccion>> responseDireccion = restTemplate.exchange(
                "http://localhost:8081/api/Direccion/" + IdDireccion,
                HttpMethod.GET,
                HttpEntity.EMPTY,
                new ParameterizedTypeReference<Result<Direccion>>() {}
            );

            if (responseDireccion.getStatusCode() == HttpStatus.OK) {
                Result<Direccion> resultDireccion = responseDireccion.getBody();
                if (resultDireccion != null && resultDireccion.correct) {
                    Usuario usuario = new Usuario();
                    usuario.setIdUsuario(IdUsuario);
                    usuario.setDirecciones(new ArrayList<>());
                    usuario.getDirecciones().add(resultDireccion.object);
                    model.addAttribute("usuario", usuario);

                    // Cargar datos adicionales (paises, etc.)
                    cargarDatosAdicionales(model, resultDireccion.object, restTemplate);
                }
            }
        } catch (Exception e) {
            model.addAttribute("error", "Error al obtener dirección");
            return "redirect:/usuario";
        }
    }

    return "UsuarioForm";
}

// Método para cargar datos adicionales
private void cargarDatosAdicionales(Model model, Direccion direccion, RestTemplate restTemplate) {
    try {
        // Cargar países (siempre)
        ResponseEntity<Result<List<Pais>>> responsePaises = restTemplate.exchange(
            "http://localhost:8081/api/pais",            
            HttpMethod.GET,
            HttpEntity.EMPTY,
            new ParameterizedTypeReference<Result<List<Pais>>>() {}
        );
        if (responsePaises.getStatusCode() == HttpStatus.OK && 
            responsePaises.getBody() != null && 
            responsePaises.getBody().correct) {
            model.addAttribute("paises", responsePaises.getBody().object);
        } else {
            model.addAttribute("paises", Collections.emptyList());
        }

        // Cargar estados (solo si hay una dirección válida con todos los datos necesarios)
        if (direccion != null && direccion.getColonia() != null && 
            direccion.getColonia().getMunicipio() != null &&
            direccion.getColonia().getMunicipio().getEstado() != null &&
            direccion.getColonia().getMunicipio().getEstado().getPais() != null) {
            
            int idPais = direccion.getColonia().getMunicipio().getEstado().getPais().getIdPais();
            
            ResponseEntity<Result<List<Estado>>> responseEstados = restTemplate.exchange(
                "http://localhost:8081/api/Estado/" + idPais,
                HttpMethod.GET,
                HttpEntity.EMPTY,
                new ParameterizedTypeReference<Result<List<Estado>>>() {}
            );
            if (responseEstados.getStatusCode() == HttpStatus.OK && 
                responseEstados.getBody() != null && 
                responseEstados.getBody().correct) {
                model.addAttribute("estados", responseEstados.getBody().object);
            } else {
                model.addAttribute("estados", Collections.emptyList());
            }
        } else {
            // Para nueva dirección o dirección sin datos completos, cargar estados vacíos
            model.addAttribute("estados", Collections.emptyList());
        }

        // Cargar municipios (solo si hay estado)
        if (direccion != null && direccion.getColonia() != null && 
            direccion.getColonia().getMunicipio() != null &&
            direccion.getColonia().getMunicipio().getEstado() != null) {
            
            int idEstado = direccion.getColonia().getMunicipio().getEstado().getIdEstado();
            
            ResponseEntity<Result<List<Municipio>>> responseMunicipios = restTemplate.exchange(
                "http://localhost:8081/api/Municipio/" + idEstado,
                HttpMethod.GET,
                HttpEntity.EMPTY,
                new ParameterizedTypeReference<Result<List<Municipio>>>() {}
            );
            if (responseMunicipios.getStatusCode() == HttpStatus.OK && 
                responseMunicipios.getBody() != null && 
                responseMunicipios.getBody().correct) {
                model.addAttribute("municipios", responseMunicipios.getBody().object);
            } else {
                model.addAttribute("municipios", Collections.emptyList());
            }
        } else {
            model.addAttribute("municipios", Collections.emptyList());
        }

        // Cargar colonias (solo si hay municipio)
        if (direccion != null && direccion.getColonia() != null && 
            direccion.getColonia().getMunicipio() != null) {
            
            int idMunicipio = direccion.getColonia().getMunicipio().getIdMunicipio();
            
            ResponseEntity<Result<List<Colonia>>> responseColonias = restTemplate.exchange(
                "http://localhost:8081/api/colonia/" + idMunicipio,
                HttpMethod.GET,
                HttpEntity.EMPTY,
                new ParameterizedTypeReference<Result<List<Colonia>>>() {}
            );
            if (responseColonias.getStatusCode() == HttpStatus.OK && 
                responseColonias.getBody() != null && 
                responseColonias.getBody().correct) {
                model.addAttribute("colonias", responseColonias.getBody().object);
            } else {
                model.addAttribute("colonias", Collections.emptyList());
            }
        } else {
            model.addAttribute("colonias", Collections.emptyList());
        }

        // Cargar roles (siempre)
        ResponseEntity<Result<List<Rol>>> responseRoles = restTemplate.exchange(
            "http://localhost:8081/api/Rol",
            HttpMethod.GET,
            HttpEntity.EMPTY,
            new ParameterizedTypeReference<Result<List<Rol>>>() {}
        );
        if (responseRoles.getStatusCode() == HttpStatus.OK && 
            responseRoles.getBody() != null && 
            responseRoles.getBody().correct) {
            model.addAttribute("roles", responseRoles.getBody().object);
        } else {
            model.addAttribute("roles", Collections.emptyList());
        }

    } catch (Exception e) {
        System.err.println("Error al cargar datos adicionales: " + e.getMessage());
        // Inicializar listas vacías para evitar errores en la vista
        model.addAttribute("paises", Collections.emptyList());
        model.addAttribute("estados", Collections.emptyList());
        model.addAttribute("municipios", Collections.emptyList());
        model.addAttribute("colonias", Collections.emptyList());
        model.addAttribute("roles", Collections.emptyList());
    }
}
        
    @PostMapping("add")
    public String Add(@ModelAttribute("usuario") Usuario usuario, BindingResult bindingResult,
                  Model model,
                  @RequestParam(value="imagenFile", required = false) MultipartFile imagen) {
    
    RestTemplate restTemplate = new RestTemplate();
    if (bindingResult.hasErrors()) {
        // Lógica para llenar los países si es necesario
        // Cargar países
        ResponseEntity<Result<List<Pais>>> responsePaises = restTemplate.exchange(
            "http://localhost:8081/api/pais",
            HttpMethod.GET,
            HttpEntity.EMPTY,
            new ParameterizedTypeReference<Result<List<Pais>>>() {}
        );
        if (responsePaises.getStatusCode() == HttpStatus.OK) {
            Result<List<Pais>> resultPaises = responsePaises.getBody();
            if (resultPaises != null && resultPaises.correct) {
                model.addAttribute("paises", resultPaises.object);
            }
        }

        // Cargar roles
        ResponseEntity<Result<List<Rol>>> responseRoles = restTemplate.exchange(
            "http://localhost:8081/api/Rol",
            HttpMethod.GET,
            HttpEntity.EMPTY,
            new ParameterizedTypeReference<Result<List<Rol>>>() {}
        );
        if (responseRoles.getStatusCode() == HttpStatus.OK) {
            Result<List<Rol>> resultRoles = responseRoles.getBody();
            if (resultRoles != null && resultRoles.correct) {
                model.addAttribute("roles", resultRoles.object);
            }
        }

        // Cargar estados, municipios y colonias si hay dirección
        if (usuario.getDirecciones() != null && !usuario.getDirecciones().isEmpty()) {
            Direccion direccion = usuario.getDirecciones().get(0);
            
            // Cargar estados si hay país
            if (direccion.getColonia() != null && 
                direccion.getColonia().getMunicipio() != null &&
                direccion.getColonia().getMunicipio().getEstado() != null &&
                direccion.getColonia().getMunicipio().getEstado().getPais() != null) {
                
                int idPais = direccion.getColonia().getMunicipio().getEstado().getPais().getIdPais();
                
                ResponseEntity<Result<List<Estado>>> responseEstados = restTemplate.exchange(
                    "http://localhost:8081/api/Estado/" + idPais,
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    new ParameterizedTypeReference<Result<List<Estado>>>() {}
                );
                if (responseEstados.getStatusCode() == HttpStatus.OK) {
                    Result<List<Estado>> resultEstados = responseEstados.getBody();
                    if (resultEstados != null && resultEstados.correct) {
                        model.addAttribute("estados", resultEstados.object);
                    }
                }
            }

            // Cargar municipios si hay estado
            if (direccion.getColonia() != null && 
                direccion.getColonia().getMunicipio() != null &&
                direccion.getColonia().getMunicipio().getEstado() != null) {
                
                int idEstado = direccion.getColonia().getMunicipio().getEstado().getIdEstado();
                
                ResponseEntity<Result<List<Municipio>>> responseMunicipios = restTemplate.exchange(
                    "http://localhost:8081/api/Municipio/" + idEstado,
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    new ParameterizedTypeReference<Result<List<Municipio>>>() {}
                );
                if (responseMunicipios.getStatusCode() == HttpStatus.OK) {
                    Result<List<Municipio>> resultMunicipios = responseMunicipios.getBody();
                    if (resultMunicipios != null && resultMunicipios.correct) {
                        model.addAttribute("municipios", resultMunicipios.object);
                    }
                }
            }

            // Cargar colonias si hay municipio
            if (direccion.getColonia() != null && 
                direccion.getColonia().getMunicipio() != null) {
                
                int idMunicipio = direccion.getColonia().getMunicipio().getIdMunicipio();
                
                ResponseEntity<Result<List<Colonia>>> responseColonias = restTemplate.exchange(
                    "http://localhost:8081/api/colonia/" + idMunicipio,
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    new ParameterizedTypeReference<Result<List<Colonia>>>() {}
                );
                if (responseColonias.getStatusCode() == HttpStatus.OK) {
                    Result<List<Colonia>> resultColonias = responseColonias.getBody();
                    if (resultColonias != null && resultColonias.correct) {
                        model.addAttribute("colonias", resultColonias.object);
                    }
                }
            }
        }
        model.addAttribute("usuario", usuario);
        return "UsuarioForm";
    
    } else {    
        ///Editar DIRECCION
        if (usuario.getIdUsuario() > 0 && usuario.getDirecciones() != null && 
            !usuario.getDirecciones().isEmpty() && 
            usuario.getDirecciones().get(0).getIdDireccion() > 0) {
            
            int IdDireccion = usuario.getDirecciones().get(0).getIdDireccion();

            // Se debe crear un objeto HttpEntity que contenga el cuerpo de la petición (la dirección a actualizar)
            HttpEntity<Direccion> requestEntity = new HttpEntity<>(usuario.getDirecciones().get(0));

            ResponseEntity<Result<Direccion>> responseDireccion = restTemplate.exchange(
                "http://localhost:8081/api/Direccion/" + IdDireccion,
                HttpMethod.PUT,
                requestEntity, 
                new ParameterizedTypeReference<Result<Direccion>>() {}
            );

            if (responseDireccion.getStatusCode() == HttpStatus.OK) {
                Result<Direccion> resultDireccion = responseDireccion.getBody();
                if (resultDireccion != null && resultDireccion.correct) {
                    model.addAttribute("usuario", usuario); 
                }
            } else {
                System.err.println("Error al actualizar la dirección. Código de estado: " + responseDireccion.getStatusCode());
                model.addAttribute("errorMessage", "Error al actualizar la dirección.");
            }
    ///EDITAR USUARIO  
        } else if (usuario.getIdUsuario() > 0 && usuario.getDirecciones() != null && 
                  !usuario.getDirecciones().isEmpty() && 
                  usuario.getDirecciones().get(0).getIdDireccion() == -1) {
            
            if (imagen != null && !imagen.isEmpty() && imagen.getOriginalFilename() != "") {
                String nombre = imagen.getOriginalFilename();
                String extension = nombre.split("\\.")[1];
                if (extension.equals("jpg")) {
                    try {
                        byte[] bytes = imagen.getBytes();
                        String base64Image = Base64.getEncoder().encodeToString(bytes);
                        usuario.setImagen(base64Image);
                    } catch (Exception ex) {
                        System.out.println("error al procesar imagen");
                    }
                }
            }

            HttpEntity<Usuario> entity = new HttpEntity<>(usuario);
            ResponseEntity<Result<Usuario>> responseUsuario = restTemplate.exchange(
                "http://localhost:8081/api/usuario" + usuario.getIdUsuario(),
                HttpMethod.PUT,
                entity,
                new ParameterizedTypeReference<Result<Usuario>>() {}
            );
            
            if (responseUsuario.getStatusCode() == HttpStatus.OK) {
                Result<Usuario> resultUsuario = responseUsuario.getBody();
                if (resultUsuario != null && resultUsuario.correct) {
                    model.addAttribute("usuario", resultUsuario.object);
                }
            }
//AGREGAR TODO
           } else if (usuario.getIdUsuario() == 0 && usuario.Direcciones.get(0).getIdDireccion() == 0) {
                if (imagen != null && imagen.getOriginalFilename() != "") {
                    String nombre = imagen.getOriginalFilename();
                    String extension = nombre.split("\\.")[1];
                    if (extension.equals("jpg"))
                            try {
                        byte[] bytes = imagen.getBytes();
                        String base64Image = Base64.getEncoder().encodeToString(bytes);
                        usuario.setImagen(base64Image);
                    } catch (Exception ex) {
                        System.out.println("error");
                    }
                }

                HttpEntity<Usuario> entity = new HttpEntity<>(usuario);
                ResponseEntity<Result<Usuario>> responseUsuario = restTemplate.exchange("http://localhost:8081/api/usuario",
                        HttpMethod.POST,
                        entity,
                        new ParameterizedTypeReference<Result<Usuario>>() {
                });
                if (responseUsuario.getStatusCode() == HttpStatusCode.valueOf(200)) {
                    Result<Usuario> resultUsuario = responseUsuario.getBody();
                    if (resultUsuario != null && resultUsuario.correct) {
                        model.addAttribute("usuario", resultUsuario.object);
                    }
                }
//Agregar DIRECCION
            } else if (usuario.getIdUsuario() > 0 && usuario.getDirecciones() != null && 
                  !usuario.getDirecciones().isEmpty() && 
                  usuario.getDirecciones().get(0).getIdDireccion() == 0) {

            // Preparar el objeto usuario con la nueva dirección
            Usuario usuarioConDireccion = new Usuario();
            usuarioConDireccion.setIdUsuario(usuario.getIdUsuario());
            usuarioConDireccion.setDirecciones(usuario.getDirecciones());
            
            HttpEntity<Usuario> entity = new HttpEntity<>(usuarioConDireccion);
            ResponseEntity<Result<Direccion>> responseDireccion = restTemplate.exchange(
                "http://localhost:8081/api/Direccion",
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<Result<Direccion>>() {}
            );
            
            if (responseDireccion.getStatusCode() == HttpStatus.OK) {
                Result<Direccion> resultDireccion = responseDireccion.getBody();
                if (resultDireccion != null && resultDireccion.correct) {
                    System.out.println("Dirección agregada exitosamente");
                } else {
                    System.err.println("Error al agregar dirección: " + 
                        (resultDireccion != null ? resultDireccion.errorMessage : "Respuesta vacía"));
                }
            } else {
                System.err.println("Error HTTP al agregar dirección: " + responseDireccion.getStatusCode());
            }
        }

        return "redirect:/usuario";
    }
}
    

    //ELIMINAR USUARIO
    @GetMapping("delete/{IdUsuario}")
    public String Delete(@PathVariable("IdUsuario") int IdUsuario) {

        RestTemplate restTemplate = new RestTemplate();

        ResponseEntity<Result<Usuario>> responseUsuario = restTemplate.exchange("http://localhost:8081/api/usuario/" + IdUsuario,
                HttpMethod.DELETE,
                HttpEntity.EMPTY,
                new ParameterizedTypeReference<Result<Usuario>>() {
        });
        if (responseUsuario.getStatusCode() == HttpStatusCode.valueOf(200)) {
            return "redirect:/usuario";
        } else {

            System.out.println("Error al eliminar el usuario. Código de estado: " + responseUsuario.getStatusCode());
            return "redirect:/Usuario";
        }
    }

    //ELIMINAR DIRECCION
    @GetMapping("deleteDirection/{IdDireccion}/{IdUsuario}")
    public String Delete(@PathVariable("IdUsuario") int IdUsuario,
            @PathVariable("IdDireccion") int IdDireccion) {
        RestTemplate restTemplate = new RestTemplate();

        ResponseEntity<Result<Direccion>> responseDireccion = restTemplate.exchange("http://localhost:8081/api/Direccion" + IdUsuario + "/direcciones/" + IdDireccion,
                HttpMethod.DELETE,
                HttpEntity.EMPTY,
                new ParameterizedTypeReference<Result<Direccion>>() {
        });
        if (responseDireccion.getStatusCode() == HttpStatusCode.valueOf(200)) {
            return "redirect:/usuario";
        } else {

            System.out.println("Error al eliminar la direccion. Código de estado: " + responseDireccion.getStatusCode());
            return "redirect:/Usuario";
        }
    }
}
