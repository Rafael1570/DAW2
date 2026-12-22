<?php

namespace App\Controller;

use App\Model\Cliente;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;

final class ClienteController extends AbstractController
{
    #[Route('/cliente/{id}', name: 'app_cliente', requirements: ['id' => '\d+'])]
    public function ficha(int $id): Response
    {
        $clientes = [
            1 => new Cliente('Ana García', new \DateTime('2024-03-15'), 'ana@example.com', '600123456'),
            2 => new Cliente('Luis Pérez', new \DateTime('2025-11-02'), 'luis@example.com'),
        ];

        return $this->render('cliente/ficha.html.twig', [
            'cliente' => $clientes[$id] ?? throw $this->createNotFoundException('Cliente no encontrado'),
        ]);
    }
}
