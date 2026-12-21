export type Friend = {
    userId: number;
    name: string;
    username: string;
    avatarUrl: string;
};

export type FriendId = {
    userId: number;
}

export type FriendshipEvent = {
	type:			'REQUESTED' | 'CANCELLED' | 'ACCEPTED' | 'REJECTED' | 'REMOVED';
	requesertId:		number;
	addresseeId:	number;
}
