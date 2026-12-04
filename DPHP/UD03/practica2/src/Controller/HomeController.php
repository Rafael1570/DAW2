<?php

namespace App\Controller;

use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;

class HomeController extends AbstractController
{
    #[Route('/home', name: 'home', methods: ['GET'])]
    public function home(Request $request): Response
    {
        $user = $request->getSession()->get('user');
        if ($user === null) {
            return $this->redirectToRoute('login');
        }

        return $this->render('home.html.twig', ['user' => $user]);
    }

    #[Route('/logout', name: 'logout', methods: ['POST'])]
    public function logout(Request $request): Response
    {
        if (!$this->isCsrfTokenValid('logout', $request->request->getString('_token'))) {
            throw $this->createAccessDeniedException();
        }

        $request->getSession()->invalidate();

        return $this->redirectToRoute('login', status: Response::HTTP_SEE_OTHER);
    }
}
