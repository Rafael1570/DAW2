<?php

namespace App\Controller;

use App\Service\UserStore;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\Form\Extension\Core\Type\CheckboxType;
use Symfony\Component\Form\Extension\Core\Type\EmailType;
use Symfony\Component\Form\Extension\Core\Type\PasswordType;
use Symfony\Component\Form\Extension\Core\Type\RepeatedType;
use Symfony\Component\Form\Extension\Core\Type\TextType;
use Symfony\Component\Form\FormError;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;
use Symfony\Component\Validator\Constraints as Assert;

class AuthController extends AbstractController
{
    #[Route('/', name: 'index', methods: ['GET', 'POST'])]
    #[Route('/login', name: 'login', methods: ['GET', 'POST'])]
    public function login(Request $request, UserStore $users): Response
    {
        $form = $this->createFormBuilder(options: ['csrf_token_id' => 'login'])
            ->add('username', TextType::class, [
                'label' => 'Usuario',
                'attr' => ['autocomplete' => 'username'],
                'constraints' => [new Assert\NotBlank(message: 'Introduce tu usuario.')],
            ])
            ->add('password', PasswordType::class, [
                'label' => 'Contraseña',
                'attr' => ['autocomplete' => 'current-password'],
                'constraints' => [
                    new Assert\NotBlank(message: 'Introduce tu contraseña.'),
                    new Assert\Length(max: 72, countUnit: Assert\Length::COUNT_BYTES),
                ],
            ])
            ->getForm()
            ->handleRequest($request);

        if ($form->isSubmitted() && $form->isValid()) {
            $data = $form->getData();
            $name = $users->authenticate($data['username'], $data['password']);
            if ($name !== null) {
                $session = $request->getSession();
                $session->migrate(true);
                $session->set('user', $name);

                return $this->redirectToRoute('home', status: Response::HTTP_SEE_OTHER);
            }

            $form->addError(new FormError('Usuario o contraseña incorrectos.'));
        }

        return $this->render('login.html.twig', ['form' => $form->createView()]);
    }

    #[Route('/registro', name: 'register', methods: ['GET', 'POST'])]
    public function register(Request $request, UserStore $users): Response
    {
        $form = $this->createFormBuilder(options: ['csrf_token_id' => 'register'])
            ->add('name', TextType::class, [
                'label' => 'Nombre',
                'attr' => ['autocomplete' => 'given-name'],
                'constraints' => [new Assert\NotBlank(message: 'Introduce tu nombre.')],
            ])
            ->add('surname', TextType::class, [
                'label' => 'Apellidos',
                'attr' => ['autocomplete' => 'family-name'],
                'constraints' => [new Assert\NotBlank(message: 'Introduce tus apellidos.')],
            ])
            ->add('email', EmailType::class, [
                'label' => 'Correo electrónico',
                'attr' => ['autocomplete' => 'email'],
                'constraints' => [
                    new Assert\NotBlank(message: 'Introduce tu correo electrónico.'),
                    new Assert\Email(message: 'Introduce un correo electrónico válido.'),
                ],
            ])
            ->add('username', TextType::class, [
                'label' => 'Usuario',
                'attr' => ['autocomplete' => 'username'],
                'constraints' => [new Assert\NotBlank(message: 'Elige un nombre de usuario.')],
            ])
            ->add('password', RepeatedType::class, [
                'type' => PasswordType::class,
                'first_options' => ['label' => 'Contraseña'],
                'second_options' => ['label' => 'Repite la contraseña'],
                'options' => ['attr' => ['autocomplete' => 'new-password']],
                'invalid_message' => 'Las contraseñas no coinciden.',
                'constraints' => [
                    new Assert\NotBlank(message: 'Introduce una contraseña.'),
                    new Assert\Length(max: 72, countUnit: Assert\Length::COUNT_BYTES, maxMessage: 'La contraseña supera el límite de 72 bytes.'),
                    new Assert\Regex(pattern: '/\x00/', match: false, message: 'La contraseña contiene un carácter no válido.'),
                ],
            ])
            ->add('terms', CheckboxType::class, [
                'label' => 'Acepto las condiciones',
                'mapped' => false,
                'required' => false,
                'constraints' => [new Assert\IsTrue(message: 'Debes aceptar las condiciones.')],
            ])
            ->getForm()
            ->handleRequest($request);

        if ($form->isSubmitted() && $form->isValid()) {
            if ($users->register($form->getData())) {
                $this->addFlash('success', 'Cuenta creada. Ya puedes iniciar sesión.');

                return $this->redirectToRoute('login', status: Response::HTTP_SEE_OTHER);
            }

            $form->get('username')->addError(new FormError('Ese nombre de usuario ya está en uso.'));
        }

        return $this->render('register.html.twig', ['form' => $form->createView()]);
    }
}
