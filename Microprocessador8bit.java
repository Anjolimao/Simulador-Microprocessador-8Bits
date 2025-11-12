package SimuladorMicroprocessador;

import java.util.HashMap;
import java.util.Map;

public class Microprocessador8bit {

    // --- Componentes da Arquitetura (Registradores e Memória) ---
    private int[] memoria;
    private Map<String, Integer> registradores;

    // Códigos de Operação (Opcodes)
    private static final int OP_MOV = 0x01; // Move dado
    private static final int OP_ADD = 0x02; // Adiciona
    private static final int OP_SUB = 0x03; // Subtrai
    private static final int OP_JMP = 0x04; // Salta (Jump)
    private static final int OP_HLT = 0xFF; // Parada (Halt)

    // Endereços de Registradores (Para ser usado como operando)
    private static final int REG_ACC = 0x00;
    private static final int REG_R1 = 0x01;
    private static final int REG_R2 = 0x02;

    public Microprocessador8bit() {
        // Inicializa a Memória (256 posições/bytes)
        memoria = new int[256];

        // Inicializa os Registradores
        registradores = new HashMap<>();
        registradores.put("PC", 0x00); // Program Counter
        registradores.put("ACC", 0x00); // Acumulador
        registradores.put("R1", 0x00); // Registrador Geral 1
        registradores.put("R2", 0x00); // Registrador Geral 2
    }

    // Método auxiliar para obter o valor de um registrador
    private int getRegValue(int regCode) {
        if (regCode == REG_ACC)
            return registradores.get("ACC");
        if (regCode == REG_R1)
            return registradores.get("R1");
        if (regCode == REG_R2)
            return registradores.get("R2");
        return 0;
    }

    // Método auxiliar para definir o valor de um registrador
    private void setRegValue(int regCode, int value) {
        // Garante que o valor é de 8-bit (0 a 255)
        int limitedValue = value & 0xFF;

        if (regCode == REG_ACC)
            registradores.put("ACC", limitedValue);
        else if (regCode == REG_R1)
            registradores.put("R1", limitedValue);
        else if (regCode == REG_R2)
            registradores.put("R2", limitedValue);
    }

    // --- Ciclo de Execução da Unidade de Controle ---
    public void run() {
        System.out.println("--- INÍCIO DA EXECUÇÃO ---");

        while (true) {
            int pc = registradores.get("PC");

            // 1. FETCH (Busca): Lê o Opcode
            int opcode = memoria[pc];

            if (opcode == OP_HLT) {
                System.out.println("\nOPCODE HLT (0xFF) encontrado. Parando a simulação.");
                break;
            }

            // Incrementa o PC para apontar para o próximo byte (operando ou próxima
            // instrução)
            registradores.put("PC", pc + 1);

            // 2. DECODE & 3. EXECUTE (Decodificação e Execução)
            System.out.printf("\n[PC: 0x%02X] Opcode: 0x%02X. ", pc, opcode);

            switch (opcode) {
                case OP_MOV:
                    // Formato: MOV R_DEST, R_SRC. Operando: R_SRC (4 bits altos) | R_DEST (4 bits
                    // baixos)
                    int operandoMov = memoria[registradores.get("PC")];
                    int rSrc = (operandoMov >> 4) & 0x0F; // Fonte
                    int rDest = operandoMov & 0x0F; // Destino
                    registradores.put("PC", registradores.get("PC") + 1); // Avança PC

                    setRegValue(rDest, getRegValue(rSrc));
                    System.out.printf("MOV R%d, R%d (Valor: %d)", rDest, rSrc, getRegValue(rDest));
                    break;

                case OP_ADD:
                    // Formato: ADD ACC, R_SRC. Operando: R_SRC
                    int operandoAdd = memoria[registradores.get("PC")];
                    rSrc = operandoAdd & 0x0F; // Fonte
                    registradores.put("PC", registradores.get("PC") + 1);

                    int resultAdd = getRegValue(REG_ACC) + getRegValue(rSrc);
                    setRegValue(REG_ACC, resultAdd);
                    System.out.printf("ADD ACC, R%d. ACC = %d", rSrc, getRegValue(REG_ACC));
                    break;

                case OP_SUB:
                    // Formato: SUB ACC, R_SRC. Operando: R_SRC
                    int operandoSub = memoria[registradores.get("PC")];
                    rSrc = operandoSub & 0x0F; // Fonte
                    registradores.put("PC", registradores.get("PC") + 1);

                    int resultSub = getRegValue(REG_ACC) - getRegValue(rSrc);
                    setRegValue(REG_ACC, resultSub);
                    System.out.printf("SUB ACC, R%d. ACC = %d", rSrc, getRegValue(REG_ACC));
                    break;

                case OP_JMP:
                    // Formato: JMP Endereço de 8-bit. Operando: Endereço (8 bits)
                    int jumpAddress = memoria[registradores.get("PC")];
                    // O PC não avança, pois o JMP define o novo PC

                    registradores.put("PC", jumpAddress);
                    System.out.printf("JMP para 0x%02X", jumpAddress);
                    break;

                default:
                    System.out.println("Opcode desconhecido: 0x" + String.format("%02X", opcode));
                    return;
            }

            // Serve para Exibir o estado dos registradores após a execução
            System.out.println("\nEstado: " + registradores);
        }
    }

    // --- Utilitários e Main ---
    public void carregarPrograma(int[] programa) {
        // Copia o array de instruções (bytes) para a memória a partir do endereço 0x00
        System.arraycopy(programa, 0, memoria, 0, programa.length);
    }

    public static void main(String[] args) {
        Microprocessador8bit cpu = new Microprocessador8bit();

        // *Necessário definir o valor inicial dos registradores R1 e R2 para o teste*
        cpu.registradores.put("R1", 10); // R1 = 10
        cpu.registradores.put("R2", 5); // R2 = 5
        cpu.registradores.put("ACC", 0); // ACC = 0

        System.out.println("--- PRÉ-EXECUÇÃO ---");
        System.out.println("Valores Iniciais: R1=10, R2=5, ACC=0");
        System.out.println("--------------------");

        // PROGRAMA DE TESTE em CÓDIGO DE MÁQUINA (Hexadecimal)
        // 0x00: ADD ACC, R1 (ACC = 0 + 10 = 10) -> 0x02, 0x01
        // 0x02: ADD ACC, R2 (ACC = 10 + 5 = 15) -> 0x02, 0x02
        // 0x04: SUB ACC, R1 (ACC = 15 - 10 = 5) -> 0x03, 0x01
        // 0x06: HLT (Parar) -> 0xFF

        int[] programa = {
                OP_ADD, REG_R1,
                OP_ADD, REG_R2,
                OP_SUB, REG_R1,
                OP_HLT
        };

        cpu.carregarPrograma(programa);
        cpu.run();

        System.out.println("\n--- RESULTADO FINAL ---");
        System.out.println("Estado Final do ACC (Esperado 10+5-10 = 5): " + cpu.registradores.get("ACC"));
    }
}
