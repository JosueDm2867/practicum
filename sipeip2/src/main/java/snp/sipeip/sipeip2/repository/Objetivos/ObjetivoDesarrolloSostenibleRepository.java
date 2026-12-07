package snp.sipeip.sipeip2.repository.Objetivos;

import org.springframework.data.jpa.repository.JpaRepository;
import snp.sipeip.sipeip2.model.Objetivos.ObjetivoDesarrolloSostenible;

public interface ObjetivoDesarrolloSostenibleRepository extends JpaRepository<ObjetivoDesarrolloSostenible, Long> {
    java.util.List<ObjetivoDesarrolloSostenible> findByEstado(String estado);
}
