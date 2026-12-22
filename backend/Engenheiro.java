package backend;


public class Engenheiro extends Habitante {

    private static final long serialVersionUID = 1L;

    private String especialidadeTecnica;

    public Engenheiro(String nome, String email, String password, String especialidadeTecnica) {
        super(nome, email, password, "Engenheiro");

         if (especialidadeTecnica == null || especialidadeTecnica.equals("")) {
             throw new IllegalArgumentException("A especialidade técnica não pode estar vazia.");
        }
        this.especialidadeTecnica = especialidadeTecnica;
 }

    public String getEspecialidadeTecnica() {
       return especialidadeTecnica;
    }

    public void setEspecialidadeTecnica(String especialidadeTecnica) {
          if (especialidadeTecnica == null || especialidadeTecnica.equals("")) {
            throw new IllegalArgumentException("A especialidade técnica não pode estar vazia.");
          }
         this.especialidadeTecnica = especialidadeTecnica;
  }



    @Override
    public String toString() {
        return super.toString() +
               " | Especialidade técnica: " + especialidadeTecnica;
    }
}
