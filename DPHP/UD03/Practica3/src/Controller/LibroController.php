<?php

namespace App\Controller;

use App\Form\LibroType;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;

final class LibroController extends AbstractController
{
    #[Route('/', name: 'libro_listar', methods: ['GET'])]
    public function listar(Request $request): Response
    {
        return $this->render('libro/lista.html.twig', [
            'libros' => $request->getSession()->get('libros', []),
        ]);
    }

    #[Route('/libros/nuevo', name: 'libro_nuevo', methods: ['GET', 'POST'])]
    public function nuevo(Request $request): Response
    {
        $formulario = $this->createForm(LibroType::class);
        $formulario->handleRequest($request);

        if ($formulario->isSubmitted() && $formulario->isValid()) {
            $sesion = $request->getSession();
            $libros = $sesion->get('libros', []);
            $libros[] = $formulario->getData();
            $sesion->set('libros', $libros);

            $this->addFlash('exito', 'Libro añadido a la biblioteca.');

            return $this->redirectToRoute('libro_listar', status: Response::HTTP_SEE_OTHER);
        }

        return $this->render('libro/nuevo.html.twig', [
            'formulario' => $formulario,
        ]);
    }
}
