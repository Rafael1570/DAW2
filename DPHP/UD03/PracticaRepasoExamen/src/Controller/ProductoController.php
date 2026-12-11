<?php

namespace App\Controller;

use App\Entity\Producto;
use App\Form\ProductoType;
use App\Repository\ProductoRepository;
use Doctrine\ORM\EntityManagerInterface;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;

final class ProductoController extends AbstractController
{
    #[Route('/productos/nuevo', name: 'app_producto_nuevo', methods: ['GET', 'POST'])]
    public function nuevo(Request $request, EntityManagerInterface $entityManager): Response
    {
        $producto = new Producto();
        $form = $this->createForm(ProductoType::class, $producto);
        $form->handleRequest($request);

        if ($form->isSubmitted() && $form->isValid()) {
            $entityManager->persist($producto);
            $entityManager->flush();

            $this->addFlash('success', sprintf('Producto guardado: %s (%d unidades).', $producto->getNombre(), $producto->getStock()));

            return $this->redirectToRoute('app_producto_nuevo', status: Response::HTTP_SEE_OTHER);
        }

        return $this->render('producto/formulario.html.twig', [
            'titulo' => 'Nuevo producto',
            'formulario' => $form,
        ]);
    }

    #[Route('/productos', name: 'app_productos', methods: ['GET'])]
    public function productos(ProductoRepository $repositorio): Response
    {
        $productos = $repositorio->findAll();

        return $this->render('producto/productos.html.twig', ['productos' => $productos]);
    }

    #[Route('/productos/{id}/editar', name: 'app_producto_editar', methods: ['GET', 'POST'])]
    public function editar(Producto $producto, Request $request, EntityManagerInterface $entityManager): Response
    {
        $form = $this->createForm(ProductoType::class, $producto);
        $form->handleRequest($request);

        if ($form->isSubmitted() && $form->isValid()) {
            $entityManager->flush();

            return $this->redirectToRoute('app_productos', status: Response::HTTP_SEE_OTHER);
        }

        return $this->render('producto/formulario.html.twig', [
            'titulo' => 'Editar producto',
            'formulario' => $form,
        ]);
    }
    #[Route('/productos/{id}/borrar', name: 'app_producto_borrar', methods: ['GET', 'POST'])]
public function borrar(Producto $producto, EntityManagerInterface $entityManager, Request $request): Response
    {
        $token = $request->getPayload()->getString('_token');

        if(!$this->isCsrfTokenValid('borrar' . $producto->getId(), $token)) {
            throw $this->createAccessDeniedException('Token de borrado invalido.');
        }
        $entityManager->remove($producto);
        $entityManager->flush();

        return $this->redirectToRoute('app_productos', status: Response::HTTP_SEE_OTHER);
    }
}
