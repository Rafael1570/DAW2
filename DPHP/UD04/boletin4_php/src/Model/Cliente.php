<?php

namespace App\Model;

final class Cliente
{
    public function __construct(
        public readonly string $nombre,
        public readonly \DateTime $fechaAlta,
        public readonly string $email,
        public readonly ?string $telefono = null,
    ) {
    }
}
