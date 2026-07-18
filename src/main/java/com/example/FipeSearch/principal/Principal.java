package com.example.FipeSearch.principal;

import com.example.FipeSearch.model.Veiculo;
import com.example.FipeSearch.services.ConsumoApi;
import com.example.FipeSearch.services.ConversorDados;

import java.util.Comparator;
import java.util.Scanner;

public class Principal {
    private Scanner leitura = new Scanner(System.in);
    private ConsumoApi consumoApi = new ConsumoApi();
    private ConversorDados conversor = new ConversorDados();

    private final String URL_BASE = "https://fipe.parallelum.com.br/api/v2/";

    public void exibirMenu(){
        var menu = """
                ----------------------------------------------                
                DIGITE UMA DAS OPÇÕES PARA BUSCA:
                ----------------------------------------------               
                carro
                moto
                caminhao                
                ----------------------------------------------
                """;
        System.out.println(menu);
        var tipoVeiculo = leitura.nextLine().toLowerCase();
        String tipoApi;

        if (tipoVeiculo.contains("carro")) {
            tipoApi = "cars";
        } else if (tipoVeiculo.contains("moto")) {
            tipoApi = "motorcycles";
        } else if (tipoVeiculo.contains("caminhao")) {
            tipoApi = "trucks";
        } else {
            System.out.println("Tipo de veículo inválido.");
            return;
        }

        var json = consumoApi.obterDados(URL_BASE + tipoApi + "/brands");
        var marcas = conversor.obterLista(json, Veiculo.class);

        marcas.stream()
                .sorted(Comparator.comparing(Veiculo::codFipe))
                .forEach(System.out::println);

        System.out.println("""
                    Selecione uma das opções para busca: 
                    
                    1 - Buscar por código da marca
                    2 - Buscar pelo nome da marca
                    
                    Ou qualquer outro caractere para pausar a aplicação
                """);
        var opcaoSelecionada = leitura.nextInt();
        if (opcaoSelecionada == 1) {
            System.out.println("Informe o código da marca para busca: ");
            var marcaVeiculo = leitura.nextInt();

            var url = URL_BASE + tipoApi + "/brands/" + marcaVeiculo + "/models";
            json = consumoApi.obterDados(url);

            var modelos = conversor.obterLista(json, Veiculo.class);

            if (modelos == null || modelos.isEmpty()) {
                System.out.println("Nenhum modelo encontrado para essa marca/código.");
                return;
            }

            System.out.println("\nModelos dessa marca: \n");
            modelos.stream()
                    .sorted(Comparator.comparing(Veiculo::codFipe))
                    .forEach(System.out::println);

        } else if (opcaoSelecionada == 2) {
            System.out.println("Informe o nome da marca para busca: ");
            leitura.nextLine();

            var nomeMarca = leitura.nextLine().toLowerCase();

            var marcaEncontrada = marcas.stream()
                    .filter(m -> m.nome().toLowerCase().contains(nomeMarca))
                    .findFirst();

            if(marcaEncontrada.isEmpty()){
                System.out.println("Marca não encontrada!");
                return;
            }

            var marcaVeiculo = marcaEncontrada.get().codFipe();

            var url = URL_BASE + tipoApi + "/brands/" + marcaVeiculo + "/models";
            json = consumoApi.obterDados(url);

            var modelos = conversor.obterLista(json, Veiculo.class);

            if (modelos == null || modelos.isEmpty()) {
                System.out.println("Nenhum modelo encontrado para essa marca/código.");
                return;
            }

            System.out.println("\nModelos dessa marca: \n");
            modelos.stream()
                    .sorted(Comparator.comparing(Veiculo::codFipe))
                    .forEach(System.out::println);
        } else {
            System.out.println("Sistema encerrado!");
        }

        var modelos = conversor.obterLista(json, Veiculo.class);

        if (modelos == null || modelos.isEmpty()) {
            System.out.println("Nenhum modelo encontrado para essa marca/código.");
            return;
        }

        System.out.println("\nModelos dessa marca: \n");
        modelos.stream()
                .sorted(Comparator.comparing(Veiculo::codFipe))
                .forEach(System.out::println);
    }
}