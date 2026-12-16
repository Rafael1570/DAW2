<?php

namespace App\Controller;

use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;

final class HomeController extends AbstractController
{
    #[Route('/home', name: 'app_home')]
    public function index(): Response
    {
        return $this->render('home/index.html.twig', [
            'productos' => $this->getProductos(),
        ]);
    }
    private function getProductos(): array{
        return[
            1=>['nombre' => 'Teclado', 'precio' => 45, 'stock' => 0],
            2=>['nombre' => 'Ratón', 'precio' => 29, 'stock' => 3],
            3=>['nombre' => 'Monitor', 'precio' => 56, 'stock' => 4],
            4=>['nombre' => 'USB', 'precio' => 10, 'stock' => 255],

        ];
    }
}
