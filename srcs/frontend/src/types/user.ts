export type User = {
    id: number;
    name: string;
    username: string;
    email: string;
    avatarUrl: string;
    twoFactor: boolean;
    role: string;
};

export type UserId = {
    userId: number;
}

export type UserProfile = {
    id: number;
    name: string;
    username: string;
    avatarUrl: string;
};

export type UserAdmin = {
    id: number;
    name: string;
    username: string;
    email: string;
    avatarUrl: string;
    twoFactor: boolean;
    role: string;
}
