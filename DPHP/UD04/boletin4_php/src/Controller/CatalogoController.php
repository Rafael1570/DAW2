<?php

namespace App\Controller;

use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;

final class CatalogoController extends AbstractController
{
    #[Route('/catalogo', name: 'app_catalogo')]
    public function listado(): Response
    {
        $productos = [
            ['nombre' => 'Teclado mecánico', 'precio' => 49.90, 'stock' => 12],
            ['nombre' => 'Monitor 24"', 'precio' => 139.00, 'stock' => 0],
            ['nombre' => 'Ratón inalámbrico', 'precio' => 19.95, 'stock' => 34],
            ['nombre' => 'Webcam HD', 'precio' => 29.50, 'stock' => 0],
        ];

        return $this->render('catalogo/listado.html.twig', [
            'productos' => $productos,
        ]);
    }
}
