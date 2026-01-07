package br.com.marceloguimaraes.todolist.utils;

import java.beans.PropertyDescriptor;
import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

public class Utils {

    /**
     * Retorna um array com os nomes das propriedades que possuem valor nulo em um
     * objeto.
     * 
     * Utiliza reflexão para inspecionar todas as propriedades do objeto source e
     * identifica quais delas possuem valor null.
     * 
     * @param source Objeto a ser inspecionado
     * @return Array de strings contendo os nomes das propriedades com valor nulo
     * 
     *         Exemplo:
     *         Se um objeto Task tem title="Teste", description=null, priority=null,
     *         o método retornará ["description", "priority"]
     */
    public static String[] getNullPropertyNames(Object source) {
        final BeanWrapper src = new BeanWrapperImpl(source);

        PropertyDescriptor[] pds = src.getPropertyDescriptors();

        Set<String> emptyNames = new HashSet<>();

        for (PropertyDescriptor pd : pds) {
            Object srcValue = src.getPropertyValue(pd.getName());

            if (srcValue == null) {
                emptyNames.add(pd.getName());
            }
        }

        String[] result = new String[emptyNames.size()];

        return emptyNames.toArray(result);
    }

    /**
     * Copia as propriedades não nulas de um objeto source para um objeto target.
     * 
     * Este método é útil para atualização parcial de objetos, onde apenas os campos
     * que não são nulos no objeto source devem sobrescrever os valores do target.
     * As propriedades com valor null no source são ignoradas, preservando os
     * valores
     * existentes no target.
     * 
     * @param source Objeto de origem contendo os novos valores
     * @param target Objeto de destino que receberá as atualizações
     * 
     *               Exemplo de uso:
     *               Task existingTask = taskRepository.findById(id);
     *               Task updates = new Task(); // title="Novo Título", outros
     *               campos null
     *               copyNonNullProperties(updates, existingTask);
     *               // Apenas o title será atualizado, demais campos preservados
     */
    public static void copyNonNullProperties(Object source, Object target) {
        BeanUtils.copyProperties(source, target, getNullPropertyNames(source));
    }
}