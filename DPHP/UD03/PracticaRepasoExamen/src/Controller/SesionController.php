<?php

namespace App\Controller;

use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\RequestStack;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\HttpFoundation\Session\SessionInterface;
use Symfony\Component\Routing\Attribute\Route;

final class SesionController extends AbstractController
{
    #[Route('/sesion', name: 'app_sesion')]
    public function index(): Response
    {
        return $this->render('sesion/index.html.twig', [
            'controller_name' => 'SesionController',
        ]);
    }
    #[Route('/sesion/guardar', name: 'app_sesion_guardar')]
public function guardar(RequestStack $request, SessionInterface $session): Response
    {
        $session = $request->getSession();
        $session->set('usuario', 'Rafa');

        return $this->redirectToRoute('app_sesion_saludo');
    }

    #[Route('/sesion/saludo', name: 'app_sesion_saludo')]
public function saludo(RequestStack $request, SessionInterface $session): Response
    {
        $session = $request->getSession();
        $usuario = $session->get('usuario', 'invitado');

        return $this-> render('sesion/saludo.html.twig',['usuario' => $usuario]);
    }

}
