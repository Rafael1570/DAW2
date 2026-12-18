<?php

namespace App\Form;

use Symfony\Component\Form\AbstractType;
use Symfony\Component\Form\Extension\Core\Type\TextType;
use Symfony\Component\Form\FormBuilderInterface;
use Symfony\Component\OptionsResolver\OptionsResolver;
use Symfony\Component\Validator\Constraints as Assert;

final class LibroType extends AbstractType
{
    public function buildForm(FormBuilderInterface $builder, array $options): void
    {
        $builder
            ->add('titulo', TextType::class, [
                'label' => 'Título',
                'constraints' => [
                    new Assert\NotBlank(message: 'Escribe el título del libro.'),
                    new Assert\Length(max: 150, maxMessage: 'El título admite hasta {{ limit }} caracteres.'),
                ],
            ])
            ->add('autor', TextType::class, [
                'label' => 'Autor o autora',
                'constraints' => [
                    new Assert\NotBlank(message: 'Escribe el nombre del autor o autora.'),
                    new Assert\Length(max: 100, maxMessage: 'El nombre admite hasta {{ limit }} caracteres.'),
                ],
            ]);
    }

    public function configureOptions(OptionsResolver $resolver): void
    {
        $resolver->setDefaults([
            'csrf_token_id' => 'libro_nuevo',
            'csrf_message' => 'El formulario ha caducado. Vuelve a enviarlo.',
        ]);
    }
}
