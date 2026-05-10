package com.example.baozistore.service;

import com.example.baozistore.exception.BusinessException;
import com.example.baozistore.exception.ResourceNotFoundException;
import com.example.baozistore.model.Pedido;
import com.example.baozistore.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteService clienteService;
    private final ProdutoService produtoService;

    public PedidoService(PedidoRepository pedidoRepository,
                         ClienteService clienteService,
                         ProdutoService produtoService) {
        this.pedidoRepository = pedidoRepository;
        this.clienteService = clienteService;
        this.produtoService = produtoService;
    }

    @Transactional
    public Pedido criar(Pedido pedido) {
        validarReferencias(pedido);
        return pedidoRepository.save(pedido);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido com id " + id + " nao encontrado."));
    }

    @Transactional
    public Pedido atualizar(Long id, Pedido pedidoAtualizado) {
        Pedido pedido = buscarPorId(id);
        validarReferencias(pedidoAtualizado);
        pedido.setClienteId(pedidoAtualizado.getClienteId());
        pedido.setProdutoId(pedidoAtualizado.getProdutoId());
        pedido.setQuantidade(pedidoAtualizado.getQuantidade());
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public void excluir(Long id) {
        Pedido pedido = buscarPorId(id);
        pedidoRepository.delete(pedido);
    }

    private void validarReferencias(Pedido pedido) {
        if (!clienteService.existe(pedido.getClienteId())) {
            throw new BusinessException("Nao e possivel salvar o pedido: cliente com id "
                    + pedido.getClienteId() + " nao existe.");
        }
        if (!produtoService.existe(pedido.getProdutoId())) {
            throw new BusinessException("Nao e possivel salvar o pedido: produto com id "
                    + pedido.getProdutoId() + " nao existe.");
        }
    }
}
