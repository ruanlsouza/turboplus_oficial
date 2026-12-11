package turboplus.turboplus.enums;


public enum Servico {

    TROCA_DE_OLEO("Troca de óleo"),
    ALINHAMENTO("Alinhamento"),
    BALANCEAMENTO("Balanceamento"),
    REVISAO_GERAL("Revisão geral"),
    FREIOS("Manutenção de freios"),
    SUSPENSAO("Manutenção de suspensão"),
    MOTOR("Manutenção de motor"),
    OUTROS("Outros");

    private final String descricao;

    Servico(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
