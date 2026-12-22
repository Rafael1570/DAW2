<?php

namespace App\Controller;

use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;

final class BlogController extends AbstractController
{
    #[Route('/blog', name: 'app_blog')]
    public function listado(): Response
    {
        return $this->render('blog/listado.html.twig', [
            'articulos' => $this->getArticulos(),
        ]);
    }

    #[Route('/blog/{id}', name: 'app_blog_articulo', requirements: ['id' => '\d+'])]
    public function articulo(int $id): Response
    {
        return $this->render('blog/articulo.html.twig', [
            'articulo' => $this->getArticulos()[$id] ?? throw $this->createNotFoundException('Artículo no encontrado'),
        ]);
    }

    private function getArticulos(): array
    {
        return [
            1 => [
                'titulo' => 'Primeros pasos con Twig',
                'resumen' => 'Qué es Twig y cómo se muestran datos en una plantilla.',
                'contenido' => 'Twig es el motor de plantillas de Symfony. El controlador prepara los datos y la plantilla decide cómo se muestran, usando variables, filtros y estructuras de control.',
                'fechaPublicacion' => new \DateTime('2026-11-10'),
            ],
            2 => [
                'titulo' => 'Herencia de plantillas',
                'resumen' => 'Cómo compartir la misma estructura entre varias páginas.',
                'contenido' => 'Con extends, una plantilla hereda la estructura de otra. La plantilla base define bloques y cada página sobrescribe solo los que necesita.',
                'fechaPublicacion' => new \DateTime('2026-11-24'),
            ],
            3 => [
                'titulo' => 'Fragmentos y macros',
                'resumen' => 'Dos formas de no repetir HTML.',
                'contenido' => 'Un fragmento se incluye con include y sirve para reutilizar un trozo de página. Una macro funciona como una función: recibe argumentos y genera HTML.',
                'fechaPublicacion' => new \DateTime('2026-12-09'),
            ],
        ];
    }
}
