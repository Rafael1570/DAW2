<?php

namespace App\Service;

use RuntimeException;
use Symfony\Component\Filesystem\Filesystem;

class UserStore
{
    private const DEMO_USERS = [
        'admin' => 'admin',
        'user25' => '2025',
        'user56' => '2026',
    ];

    private string $directory;

    public function __construct(string $projectDir, private readonly Filesystem $filesystem)
    {
        $this->directory = $projectDir.'/var/usuarios';
    }

    public function authenticate(string $username, string $password): ?string
    {
        if (isset(self::DEMO_USERS[$username])) {
            return hash_equals(self::DEMO_USERS[$username], $password) ? $username : null;
        }

        $file = $this->userFile($username);
        if (!is_file($file)) {
            return null;
        }

        $user = json_decode(file_get_contents($file), true, flags: JSON_THROW_ON_ERROR);

        return password_verify($password, $user['passwordHash']) ? $user['name'] : null;
    }

    public function register(array $data): bool
    {
        $username = $data['username'];
        if (isset(self::DEMO_USERS[$username])) {
            return false;
        }

        $this->filesystem->mkdir($this->directory);
        $lock = fopen($this->directory.'/registro.lock', 'c');
        if ($lock === false) {
            throw new RuntimeException('No se pudo abrir el archivo de bloqueo.');
        }

        try {
            if (!flock($lock, LOCK_EX)) {
                throw new RuntimeException('No se pudo bloquear el registro.');
            }

            $file = $this->userFile($username);
            if (is_file($file)) {
                return false;
            }

            $user = [
                'name' => $data['name'],
                'surname' => $data['surname'],
                'email' => $data['email'],
                'username' => $username,
                'passwordHash' => password_hash($data['password'], PASSWORD_BCRYPT),
            ];
            $this->filesystem->dumpFile($file, json_encode($user, JSON_THROW_ON_ERROR));

            return true;
        } finally {
            fclose($lock);
        }
    }

    private function userFile(string $username): string
    {
        return $this->directory.'/'.hash('sha256', $username).'.json';
    }
}
