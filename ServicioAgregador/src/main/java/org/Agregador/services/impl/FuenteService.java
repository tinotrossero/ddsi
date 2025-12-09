package org.Agregador.services.impl;

import org.Agregador.helpers.NormalizadorStrings;
import org.Agregador.models.dtos.input.NombreFuenteDTO;
import org.Agregador.models.dtos.output.FuenteDTO;
import org.Agregador.models.dtos.output.NombreFuenteODTO;
import org.Agregador.models.entities.Coleccion.Fuente;
import org.Agregador.models.entities.Coleccion.TipoFuente;
import org.Agregador.models.repository.IFuenteRepository;
import org.Agregador.models.repository.IHechoRepository;
import org.Agregador.services.IAServiceEstatica;
import org.Agregador.services.IAServiceProxy;
import org.Agregador.services.IFuenteService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FuenteService implements IFuenteService {

    private final IFuenteRepository fuenteRepository;
    private final NormalizadorStrings normalizadorStrings;
    IAServiceProxy serviceProxy;
    IAServiceEstatica  serviceEstatica;
    IHechoRepository hechoRepository;

    public FuenteService(IAServiceProxy serviceProxy, IAServiceEstatica serviceEstatica, IFuenteRepository fuenteRepository, IHechoRepository   hechoRepository, NormalizadorStrings normalizadorStrings) {
        this.serviceProxy = serviceProxy;
        this.serviceEstatica = serviceEstatica;
        this.fuenteRepository = fuenteRepository;
        this.normalizadorStrings = normalizadorStrings;
        this.hechoRepository = hechoRepository;
    }

    @Override
    public void enviarFuentes(List<NombreFuenteDTO> rutas) {
        boolean existenFuentesEstaticas = rutas.stream().anyMatch(dto -> obtenerTipoFuente(dto.getTipo()).equals(TipoFuente.ESTATICA));
        boolean existenFuentesProxy = rutas.stream().anyMatch(dto -> obtenerTipoFuente(dto.getTipo()).equals(TipoFuente.PROXY));
        List<NombreFuenteODTO> nombresFuenteEstatica = List.of();
        List<NombreFuenteODTO> nombresFuenteProxy = List.of();
        if(existenFuentesEstaticas) {
             nombresFuenteEstatica = rutas.stream()
                    .filter(dto -> obtenerTipoFuente(dto.getTipo()).equals(TipoFuente.ESTATICA))
                    .map(nombreFuenteDTO -> new NombreFuenteODTO(nombreFuenteDTO.getNombre()))
                    .toList();
        }
        if(existenFuentesProxy) {
             nombresFuenteProxy = rutas.stream()
                    .filter(nombre -> obtenerTipoFuente(nombre.getTipo()).equals(TipoFuente.PROXY))
                    .map(nombreFuenteDTO -> new NombreFuenteODTO(nombreFuenteDTO.getNombre()))
                    .toList();
        }
        // A VER... enviar fuentes va a terminar de ejecutar y los enviarFuentes
        // se separan del flujo mediante el .block()

        serviceEstatica.enviarFuentes(nombresFuenteEstatica).subscribe();
        serviceProxy.enviarFuentes(nombresFuenteProxy).subscribe();
    }

    @Override
    public void cargarFuentes(List<NombreFuenteDTO> nombresFuentes){

        System.out.println(">>> Iniciando carga de fuentes. Cantidad recibida: " + nombresFuentes.size());

        for (NombreFuenteDTO nombreFuenteDTO : nombresFuentes) {

            String nombreNormalizado = normalizadorStrings.normalizar(nombreFuenteDTO.getNombre());
            String tipoNormalizado = normalizadorStrings.normalizar(nombreFuenteDTO.getTipo());

            System.out.println("\n>>> Procesando fuente:");
            System.out.println("    - Nombre recibido: " + nombreFuenteDTO.getNombre());
            System.out.println("    - Nombre normalizado: " + nombreNormalizado);
            System.out.println("    - Tipo normalizado: " + tipoNormalizado);

            TipoFuente tipoFuente = obtenerTipoFuente(tipoNormalizado);

            if (fuenteRepository.existsByNombre(nombreNormalizado)) {
                System.out.println("    ⚠ La fuente YA EXISTE en BD → " + nombreNormalizado);
                continue; // no la creamos de nuevo
            }

            try {
                Fuente fuente = new Fuente(tipoFuente, nombreNormalizado);
                fuenteRepository.save(fuente);

                System.out.println("    ✅ Fuente creada con éxito:");
                System.out.println("       - ID: " + fuente.getId());
                System.out.println("       - Nombre: " + fuente.getNombre());
                System.out.println("       - Tipo: " + fuente.getTipoFuente());

            } catch (Exception e) {
                System.out.println("    ❌ ERROR al crear la fuente: " + nombreNormalizado);
                e.printStackTrace();
            }
        }

        System.out.println("\n>>> Enviando fuentes...");
        this.enviarFuentes(nombresFuentes);

        System.out.println(">>> Finalizó cargarFuentes()");
    }


    @Override
    public void eliminarFuente(Long id){
        hechoRepository.softDeleteByFuenteId(id);
        Fuente fuente = fuenteRepository.findById(id).get();

        if(fuente.getTipoFuente().equals(TipoFuente.ESTATICA))
            serviceEstatica.bajaFuente(fuente.getNombre()).subscribe();
        else if(fuente.getTipoFuente().equals(TipoFuente.PROXY))
            serviceProxy.bajaFuente(fuente.getNombre()).subscribe();
        fuenteRepository.deleteById(id);

    }


    //NO DEBE DEVOLVER PROXY
    @Override
    public List<FuenteDTO> buscar(){
       List<Fuente> fuentes = fuenteRepository.findAll();

       return fuentes.stream().map(this::fuenteToDTO).filter(fuenteDTO -> !fuenteDTO.getTipo().equals("PROXY")).toList();
    }

    public FuenteDTO fuenteToDTO(Fuente fuente){
        FuenteDTO dto = new FuenteDTO();

        dto.setId(fuente.getId());
        dto.setNombre(fuente.getNombre());
        dto.setTipo(fuente.getTipoFuente().toString());
        return dto;
    }



    public TipoFuente obtenerTipoFuente(String tipo){
        return switch (tipo) {
            case "DINAMICA" -> TipoFuente.DINAMICA;
            case "ESTATICA" -> TipoFuente.ESTATICA;
            case "PROXY" -> TipoFuente.PROXY;
            default -> null;
        };
    }
}
