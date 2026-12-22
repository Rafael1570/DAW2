<?php

namespace App\Controller;

use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;
use Symfony\Component\Validator\Constraints as Assert;
use Symfony\Component\Validator\Validator\ValidatorInterface;

final class RegistroController extends AbstractController
{
    #[Route('/registro', name: 'app_registro', methods: ['GET', 'POST'])]
    public function registro(Request $request, ValidatorInterface $validator): Response
    {
        $valores = [];
        foreach (['nombre', 'apellidos', 'email', 'usuario', 'password'] as $campo) {
            $valores[$campo] = $request->request->getString($campo);
        }

        $errores = [];
        if ($request->isMethod('POST')) {
            $obligatorio = new Assert\NotBlank(message: 'Este campo es obligatorio.', normalizer: 'trim');
            $violaciones = $validator->validate($valores, new Assert\Collection([
                'nombre' => $obligatorio,
                'apellidos' => $obligatorio,
                'email' => [$obligatorio, new Assert\Email(message: 'El email no es válido.')],
                'usuario' => $obligatorio,
                'password' => $obligatorio,
            ]));

            foreach ($violaciones as $violacion) {
                $errores[trim($violacion->getPropertyPath(), '[]')] ??= $violacion->getMessage();
            }

            if (!$errores) {
                $this->addFlash('exito', 'Registro completado.');

                return $this->redirectToRoute('app_registro');
            }
        }

        unset($valores['password']);

        // Turbo solo muestra la respuesta a un formulario si es una redirección o un error 4xx/5xx.
        return $this->render('registro/formulario.html.twig', [
            'valores' => $valores,
            'errores' => $errores,
        ], new Response(status: $errores ? Response::HTTP_UNPROCESSABLE_ENTITY : Response::HTTP_OK));
    }
}
