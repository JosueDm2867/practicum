package snp.sipeip.sipeip2.service.Usuario;
import java.util.List;
import org.springframework.data.domain.*;
import snp.sipeip.sipeip2.model.Usuario.Usuario;
import snp.sipeip.sipeip2.dto.Usuario.*;
public interface UsuarioService {
 List<Usuario> listarTodos();
 Usuario guardar(Usuario usuario);
 Usuario buscarPorId(Long id);
 void eliminar(Long id);
 Page<UsuarioResponse> paginar(String buscar,String estado,Long rol,Pageable pageable);
 UsuarioResponse crear(UsuarioRequest req);
 UsuarioResponse actualizar(Long id,UsuarioRequest req);
 UsuarioResponse cambiarEstado(Long id,String estado);
}
